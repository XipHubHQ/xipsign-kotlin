#!/bin/sh
# Makes the SDK from openapi.json, the API's document: scripts/sdk-document.jq writes the document
# it is generated from, openapi-generator 7.17.0 generates the client from that with
# openapi-generator.yaml, this script changes what it writes as each step below says, and writes
# FilledKinds.kt from the kinds of filled values and ApiVersion.kt from the document's info.version
# and server and the version the settings give the SDK. Nothing it writes is edited by hand. XipSign.kt and the SDK's other own files are left as
# they are.
# The generator is openapi-generator-cli on the PATH or, where OPENAPI_GENERATOR_JAR names one, that
# jar run by java. Nothing is fetched.
set -eu
cd "$(dirname "$0")/.."

sources=src/main/kotlin/com/xiphub/xipsign/sdk/kotlin
own=com.xiphub.xipsign.sdk.kotlin

generator() {
  if [ -n "${OPENAPI_GENERATOR_JAR:-}" ]; then
    java -jar "$OPENAPI_GENERATOR_JAR" "$@"
  else
    openapi-generator-cli "$@"
  fi
}
have=$(generator version)
if [ "$have" != 7.17.0 ]; then
  echo "openapi-generator is $have, and this SDK is generated with 7.17.0." >&2
  exit 1
fi

if ! version=$(jq -er '.info.version | select(test("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))' openapi.json); then
  echo "openapi.json's info.version is not a day, as 2026-09-26 is." >&2
  exit 1
fi
if ! origin=$(jq -er '.servers
  | select(length == 1 and (.[0] | keys) == ["url"])
  | .[0].url | select(test("^https://[a-z0-9.-]+$"))' openapi.json); then
  echo "openapi.json's servers aren't one https address." >&2
  exit 1
fi
sdk=$(sed -n 's/^artifactVersion: \([0-9][0-9.]*\)$/\1/p' openapi-generator.yaml)
if [ -z "$sdk" ]; then
  echo "openapi-generator.yaml's artifactVersion gives the SDK no version." >&2
  exit 1
fi

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
jq -f scripts/sdk-document.jq openapi.json > "$work/openapi.json"

# The Kotlin files the last run wrote go first, so that one the document no longer makes doesn't stay.
if [ -f .openapi-generator/FILES ]; then
  grep -E '^src/main/kotlin/([A-Za-z0-9_]+/)*[A-Za-z0-9_]+\.kt$' .openapi-generator/FILES |
    while IFS= read -r file; do
      rm -f "./$file"
    done
fi

generator generate -g kotlin -i "$work/openapi.json" -o . -c openapi-generator.yaml

# Rewrites a generated file with an awk program, given last, which stops the run where the generator
# wrote the file another way than the program knows.
rewrite() {
  file=$1
  shift
  if ! awk "$@" "$file" > "$work/rewritten"; then
    echo "openapi-generator wrote $file another way: see what scripts/generate.sh should do with it." >&2
    exit 1
  fi
  cat "$work/rewritten" > "$file"
}

# A member a request leaves unset isn't sent. As generated, it goes as null, which the API refuses.
# And nothing else in the process changes how a request is written: the two settings the generator
# lets any code in the process give Serializer, which writes every request, go, with the flags that
# guard them, their imports and the blank lines around them. An answer is read by answerJson, in
# Answers.kt, never by Serializer.
rewrite "$sources/infrastructure/Serializer.kt" '
  /^import kotlinx[.]serialization[.](json[.]JsonBuilder|modules[.]SerializersModuleBuilder)$/ { imports++; next }
  /^    private var is(Adapters|Json)Initialized = false$/ { flags++; next }
  /^        is(Adapters|Json)Initialized = true$/ { marks++; next }
  /^    var kotlinxSerialization(Adapters|Json)Configuration: / { hooks++; skip = 1; next }
  skip { if ($0 ~ /^        [}]$/) skip = 0; next }
  /^            apply[(]kotlinxSerialization(Adapters|Json)Configuration[)]$/ { applied++; next }
  /^$/ { blank = 1; next }
  {
    if (blank && last !~ /[{]$/ && $0 !~ /^ *[}]/) print ""
    blank = 0
  }
  /^    val kotlinxSerializationJson: Json by lazy [{]$/ {
    print "    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)"
    declared++
  }
  { print; last = $0 }
  /^            encodeDefaults = true$/ { print "            explicitNulls = false"; unsent++ }
  END { exit !(imports == 2 && flags == 2 && marks == 2 && hooks == 2 && applied == 2 && declared == 1 && unsent == 1) }
'

# The client's fields for keys and passwords, one each for the whole process, go: nothing reads them.
# An answer is read by readAnswer, in Answers.kt, which holds each member to the JSON type the
# document gives it, refuses a member the document names as required where it is missing, and takes
# a null only where the document lets that member be null, as the API sends one; the import the
# generator's own reading took goes with it. A call with nothing to answer goes through on a 204
# alone: the generator reads it no body, which the step after would take for an unreadable answer,
# and another success, such as a gateway's page, is not the call's.
# A decoder's error quotes what it could not read, an address or a time that could not be read among
# them, so the error thrown in its place quotes nothing. And a successful answer that holds nothing,
# empty or null, came back as a success with no data, and one of a type the client doesn't read,
# such as a page of HTML, as another error: each is the same error. A refused call's error keeps the
# body only where it reads as the API's refusal. The generator's notes to itself go too.
rewrite "$sources/infrastructure/ApiClient.kt" -v own="$own" '
  /^        val apiKey(Prefix)?: MutableMap<String, String> = mutableMapOf\(\)$/ { cut++; next }
  /^        var (username|password|accessToken): String\? = null$/ { cut++; next }
  /^ *\/\/ TODO/ { notes++; next }
  /^import kotlinx[.]serialization[.]decodeFromString$/ { unused++; next }
  /^                Serializer\.kotlinxSerializationJson\.decodeFromString<T>\(bodyContent\)$/ {
    print "                try {"
    print "                    " own ".readAnswer<T>(bodyContent)"
    print "                } catch (unread: Exception) {"
    print "                    throw " own ".UnreadableAnswer(response.code)"
    print "                }"
    wrapped++
    next
  }
  /^                    responseBody\(it, accept\),$/ {
    print "                    if (T::class.java != Unit::class.java) {"
    print "                        responseBody<T>(it, accept)"
    print "                            ?: throw " own ".UnreadableAnswer(it.code)"
    print "                    } else if (it.code == 204) {"
    print "                        Unit as T"
    print "                    } else {"
    print "                        throw " own ".UnreadableAnswer(it.code)"
    print "                    },"
    held++
    next
  }
  /^            else ->  throw UnsupportedOperationException\("responseBody currently only supports / {
    print "            else -> throw " own ".UnreadableAnswer(response.code)"
    other++
    next
  }
  /^                    it\.body\?\.string\(\),$/ {
    print "                    it.body?.string()?.takeIf { body -> " own ".readRefusal(body) != null },"
    refused++
    next
  }
  { print }
  END { exit !(cut == 5 && notes == 3 && unused == 1 && wrapped == 1 && held == 1 && other == 1 && refused == 2) }
'

# An error status's message holds its status alone, never its body, which an app's log would keep:
# XipSign.refusal reads the API's refusal from the exception's response. A 1xx or a 3xx can't be
# read, and its error keeps the status, as each call's comment and its @Throws say; and a success
# that can't be read throws the same error from the call that answers an ApiResponse, whose comment
# and @Throws say so too. And a call that
# takes an id refuses one the path would read as another path, empty, . or .., as the call would
# write it into the path, before anything is sent.
ids=$(jq '[.paths | to_entries[] | select(.key | contains("{id}")) | .value[] | objects] | length' "$work/openapi.json")
rewrite "$sources/api/XipSignApi.kt" -v own="$own" -v ids="$ids" '
  /throw ServerException[(]"Server error : / { held += sub(/ [$][{]localVarError[.]body[}]"/, "\""); server++ }
  /^            ResponseType[.](Informational|Redirection) -> throw UnsupportedOperationException[(]/ {
    sub(/throw UnsupportedOperationException[(].*$/, "throw " own ".UnreadableAnswer(localVarResponse.statusCode)")
    unread++
  }
  $0 == "     * @throws UnsupportedOperationException If the API returns an informational or redirection response" {
    print "     * @throws " own ".UnreadableAnswer If the answer can\047t be read"
    described++
    next
  }
  /^    @Throws[(]IllegalStateException::class, IOException::class, UnsupportedOperationException::class, ClientException::class, ServerException::class[)]$/ {
    sub(/UnsupportedOperationException::class/, own ".UnreadableAnswer::class")
    declared++
  }
  /^     [*] @return ApiResponse<[A-Za-z0-9]+[?]> *$/ { answers = 1 }
  /^    @Throws[(]IllegalStateException::class, IOException::class[)]$/ {
    sub(/IOException::class/, "&, " own ".UnreadableAnswer::class")
    responded++
  }
  { print }
  answers && /^     [*] @throws IOException Rethrows the OkHttp execute method exception *$/ {
    print "     * @throws " own ".UnreadableAnswer If the answer can\047t be read"
    answers = 0
    responses++
  }
  /^    fun [A-Za-z0-9]+RequestConfig[(]id: kotlin[.]String[,)]/ {
    name = $2
    sub(/RequestConfig[(].*$/, "", name)
    print "        // An id the path would read as another path, empty, . or .., is sent nowhere."
    print "        require(!encodeURIComponent(id).matches(Regex(\"\\\\.{0,2}\"))) { \"" name " needs an id.\" }"
    guarded++
  }
  /"[{]"[+]"id"[+]"[}]"/ { paths++ }
  END {
    exit !(server > 0 && held == server && unread == 2 * server && described == server &&
           declared == server && responses == server && responded == server && ids > 0 &&
           guarded == ids && paths == ids)
  }
'

# A data class prints every member it holds. An address an answer holds is its own credential, and so
# is a new webhook's secret: in each of the models that hold one, as scripts/sdk-document.jq names
# them, it prints as *.
for credential in SealedCopyDownload:url SigningSession:embedUrl DraftCreated:prepareUrl \
    SigningRequestDocumentsInnerLink:url WebhookCreated:secret; do
  model=${credential%%:*}
  member=${credential#*:}
  rewrite "$sources/model/$model.kt" -v model="$model" -v member="$member" '
    $0 == "data class " model " (" { constructor = 1 }
    constructor && /^    (@Contextual .* )?val [^:]+:/ {
      match($0, /val [^:]+:/)
      name = substr($0, RSTART + 4, RLENGTH - 5)
      label = name
      gsub(/`/, "", label)
      if (label == member) held++
      printed = printed (printed == "" ? "" : ", ") label "=" (label == member ? "*" : "${" name "}")
    }
    # The constructor ends the class, or opens its body where the class has one.
    constructor && /^[)]( [{])?$/ {
      constructor = 0
      print ") {"
      print "    // What is its own credential prints as *."
      print "    override fun toString(): kotlin.String ="
      print "        \"" model "(" printed ")\""
      print ($0 == ")" ? "}" : "")
      written++
      next
    }
    { print }
    END { exit !(held == 1 && written == 1) }
  '
done

# What a signing request shows as filled in is one of several kinds, which FilledValue.kt reads by
# the kinds FilledKinds.kt holds, written here from the document: the model is read and written by
# it, and keeps the members its kind doesn't name. The step stops where the model holds a member
# FilledValue.kt doesn't read.
rewrite "$sources/model/SigningRequestFilledInnerValue.kt" -v own="$own" '
  $0 == "@Serializable" { print "@Serializable(with = " own ".FilledValue::class)"; marked++; next }
  /^    (@Contextual )?@SerialName[(]value = "[a-z0-9_]+"[)]$/ {
    match($0, /"[a-z0-9_]+"/)
    held = held " " substr($0, RSTART + 1, RLENGTH - 2)
  }
  $0 == "    val signer: SigningRequestFilledInnerValueSigner? = null" {
    print $0 ","
    print ""
    print "    /** The members its kind doesn\047t name, as they came: each member of a kind added since. */"
    print "    val otherMembers: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap())"
    kept++
    next
  }
  { print }
  END { exit !(marked == 1 && kept == 1 && held == " kind text day checked name mark_sha256 signer") }
'
kinds=$(jq -r '.components.schemas.SigningRequest.properties.filled.items.properties.value."x-xipsign-kinds"[]
  | "    \"\(.kind)\" to setOf(\(.members | map("\"\(.)\"") | join(", "))),"' "$work/openapi.json")
cat > "$sources/FilledKinds.kt" <<EOF
/* Generated by scripts/generate.sh from the kinds of openapi.json's filled values. Do not edit. */

package com.xiphub.xipsign.sdk.kotlin

// Each kind of value a signing request shows as filled in, and the members it holds beside its kind.
internal val FILLED_KINDS: Map<String, Set<String>> = mapOf(
$kinds
)
EOF

# The generator writes a comment's characters as HTML entities, which a reader of the sources would
# see as they are: each comment's are written back.
grep -E '^src/main/kotlin/.*\.kt$' .openapi-generator/FILES > "$work/kotlin"
while IFS= read -r file; do
  awk '
    /^[ \t]*\/[*]/ { inside = 1 }
    inside {
      if ($0 ~ /[*]\//) {
        inside = 0
      }
      gsub(/\\&quot;/, "\"")
      gsub(/&quot;/, "\"")
      gsub(/&#39;/, "\047")
      gsub(/&#x60;/, "`")
      gsub(/&#x3D;/, "=")
      gsub(/&lt;/, "<")
      gsub(/&gt;/, ">")
      gsub(/&amp;/, "\\&")
    }
    { print }
  ' "$file" > "$work/comments.kt"
  cat "$work/comments.kt" > "$file"
done < "$work/kotlin"

# The generator's own words go, as scripts/comments.awk says: the head that names it, its note on a
# setting of its own, and the lines of a doc comment that say a name back, what the signature shows
# or what a name is for, or that aren't true. No line is left that names it.
while IFS= read -r file; do
  rewrite "$file" -v path="$file" -f scripts/comments.awk
done < "$work/kotlin"
if grep -rn -E 'openapi-generator[.]tech|OpenAPI Generator' src/main/kotlin; then
  echo "openapi-generator left a line that names it: see what scripts/comments.awk should cut." >&2
  exit 1
fi

if grep -rn -E 'println|System\.(out|err)|printStackTrace|java\.util\.logging|Logger|HttpLoggingInterceptor|TODO|FIXME|&(lt|gt|amp|quot|#x?[0-9A-Fa-f]+);' src/main/kotlin; then
  echo "openapi-generator wrote a line that logs, a marker or an HTML entity: see how to leave it out." >&2
  exit 1
fi

cat > "$sources/ApiVersion.kt" <<EOF
/* Generated by scripts/generate.sh from openapi.json's info.version and server, and the version
   openapi-generator.yaml gives the SDK. Do not edit. */

package com.xiphub.xipsign.sdk.kotlin

/** The version of XipSign's API this SDK is made from, and where it answers. */
internal object ApiVersion {
    const val API_VERSION: String = "$version"
    const val SDK_VERSION: String = "$sdk"
    const val ORIGIN: String = "$origin"
}
EOF
