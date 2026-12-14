# Writes the document openapi-generator generates the SDK from, out of openapi.json, the API's
# document. Each step sets aside what the SDK doesn't offer or XipSign sends on every request, or
# what the generated code would read more narrowly than the API answers, and refuses a document
# whose shape the step doesn't know, so that a change there is looked at before the SDK is
# generated. openapi.json itself is what the specs read the SDK's requests against.

def operations(f): .paths |= map_values(map_values(if type == "object" then f else . end));

# Each $ref a value holds.
def refs: [.. | objects | ."$ref"? | strings];

# The references a list of references leads to, the ones themselves among them.
def reachable($document):
  {seen: [], todo: .}
  | until(.todo == [];
      .todo[0] as $ref
      | .todo |= .[1:]
      | if (.seen | index($ref)) != null then .
        else .seen += [$ref] | .todo += ($document | getpath($ref | ltrimstr("#/") | split("/")) | refs)
        end)
  | .seen;

# The schema a reference names.
def named($document): . as $ref | $document | getpath($ref | ltrimstr("#/") | split("/"));

# The SDK takes an org's API key alone, which XipSign sends on every request, and every operation
# takes it: the document's security is set aside, so that no call takes a credential of its own.
[{"bearerAuth": []}] as $key
| if (.components.securitySchemes | keys) != ["bearerAuth"]
    or (.components.securitySchemes.bearerAuth | {type, scheme}) != {"type": "http", "scheme": "bearer"}
    or .security != $key
    or [.paths[][] | objects | select(has("security") and .security != $key)] != []
  then error("openapi.json's security isn't an API key, as a bearer token, on every operation: see what the SDK should offer before generating it")
  else . end
| del(.components.securitySchemes, .security)
| operations(del(.security))

# XipSign names API_VERSION in Xip-Version on every request, so no call takes a version of its own.
| .info.version as $version
| if (.components.parameters.XipVersion | .name != "Xip-Version" or .in != "header" or (.required // false) or .schema.enum != [$version]) then
    error("openapi.json's Xip-Version isn't an optional header taking \($version) alone: see how the SDK should offer a choice of versions before generating it")
  else . end
| operations(if has("parameters") then .parameters |= map(select(. != {"$ref": "#/components/parameters/XipVersion"})) else . end)
| del(.components.parameters.XipVersion)
| if [.. | objects | select(.name? == "Xip-Version" or ."$ref"? == "#/components/parameters/XipVersion")] != [] then
    error("openapi.json names Xip-Version somewhere other than its parameter XipVersion: see how the SDK should send it before generating it")
  else . end

# Every call takes one tag, so that they sit in one class, XipSignApi, which XipSign makes.
| del(.tags)
| operations(.tags = ["XipSign"])

# A path's parameter is an id, which scripts/generate.sh refuses where it would name another path:
# empty, . or .., as the call would write it into the path.
| . as $document
| if [.paths[][] | objects | .parameters[]? | if has("$ref") then ."$ref" | named($document) else . end
      | select(.in? == "path") | select(.name != "id" or .required != true or .schema.type != "string")] != [] then
    error("a path parameter of openapi.json isn't a required id, a string: see how the SDK should refuse one that names another path before generating it")
  else . end

# The webhooks are XipSign's requests to your server, which the generator would make into methods
# that post an event to the API. The body every one of them carries, WebhookEvent, stays typed, as
# what XipSign.verifyWebhook answers. Its data is the envelope as Envelope has it, member for
# member, so the event names Envelope there: an event's envelope and a call's are one type.
| "#/components/schemas/WebhookEvent" as $event
| if ([.webhooks[][] | .requestBody.content["application/json"].schema."$ref"] | unique) != [$event] then
    error("openapi.json's webhooks don't each carry WebhookEvent alone: see which bodies the SDK should type before generating it")
  else . end
| del(.webhooks)
| if .components.schemas.WebhookEvent.properties.data != .components.schemas.Envelope then
    error("WebhookEvent's data isn't the Envelope schema, member for member: see how the SDK should type an event before generating it")
  else . end
| .components.schemas.WebhookEvent.properties.data = {"$ref": "#/components/schemas/Envelope"}

# Every answer is JSON, and none is a redirect: scripts/generate.sh reads nothing else as an answer.
| if [.paths[][] | objects | .responses[] | select(has("content")) | .content | keys[] | select(. != "application/json")] != []
    or [.paths[][] | objects | .responses | keys[] | select(startswith("3"))] != []
  then error("openapi.json answers a media type other than JSON, or a redirect: see how the SDK should read it before generating it")
  else . end

# A date-time a call takes in its query would be written by the client's serializer in a form of its
# own: none is taken, and the step refuses one, so that how it is written is looked at first.
| if [.paths[][] | objects | .parameters[]? | select(.in? == "query" and .schema.format? == "date-time")] != [] then
    error("an operation of openapi.json takes a date-time in its query: see how the SDK should write it before generating it")
  else . end

# What no call of the SDK and no webhook body leads to goes, so that no class is written for it and
# the steps below read only what the SDK holds.
| . as $document
| (((.paths | refs) + [$event]) | reachable($document)) as $used
| .components |= with_entries(
    .key as $section
    | .value |= with_entries(select("#/components/\($section)/\(.key)" as $ref | $used | index($ref) != null)))

# A request body is JSON by a reference to one of the schemas, and no schema is both sent and
# answered, so that each step below knows a schema as the one or the other.
| . as $document
| [.paths[][] | objects | select(has("requestBody")) | .requestBody] as $bodies
| if [$bodies[] | select((.content | keys) != ["application/json"] or (.content["application/json"].schema | keys) != ["$ref"])] != [] then
    error("a request body in openapi.json isn't JSON by a reference to one of its schemas: see how the SDK should write it before generating it")
  else . end
| [[$bodies[].content["application/json"].schema."$ref"] | reachable($document)[]] as $sent
| [((([.paths[][] | objects | .responses[]] | refs) + [$event]) | reachable($document))[]] as $answered
| if [$sent[] | select(. as $ref | $answered | index($ref) != null)] != [] then
    error("a schema of openapi.json is both sent and answered: see how the SDK should read and write it before generating it")
  else . end

# A request's member that may be null would be written as one left out, since the client leaves out
# what is null: no request member may be null, and the step refuses one, so that how it is sent is
# looked at.
| if [$sent[] | named($document) | .. | objects
      | select(((.anyOf? // []) | any(.type? == "null")) or ((.type? | type) == "array"))] != []
  then error("a request member of openapi.json may be null: see how the SDK should send null before generating it")
  else . end

# A field an envelope is sent with is one of six kinds, each of the same members but for the value
# a text field and a checkbox take, a text and a tick. The generator would write the choice as six
# classes tried in turn on reading, which four kinds of one shape all match: the six become one
# shape, its kind the string it is and its value any JSON value, which the API checks against the
# kind.
| ["document", "height", "kind", "page", "recipient", "width", "x", "y"] as $members
| .components.schemas.CreateEnvelope.properties.fields.items as $items
| [$items.oneOf[]?] as $kinds
| if ($items | keys) != ["oneOf"]
    or [$kinds[] | select(.type != "object" or .additionalProperties != false or (.required | sort) != $members
        or .properties.kind != {"type": "string", "const": .properties.kind.const} or (.properties.kind.const | type) != "string")] != []
    or ([$kinds[].properties.kind.const] | unique | length) != ($kinds | length)
    or ([$kinds[] | .properties | del(.kind, .value)] | unique | length) != 1
    or ([$kinds[] | .properties | keys - $members] | add | unique) != ["value"]
  then error("openapi.json's fields aren't kinds of one shape and a value: see how the SDK should write them before generating it")
  else . end
| .components.schemas.CreateEnvelope.properties.fields.items = {
    type: "object",
    properties: (($kinds[0].properties | .kind = {type: "string"}) + {value: {}}),
    required: $kinds[0].required,
    additionalProperties: false
  }

# What is left of a oneOf or an anyOf says a member may be null.
| if [.components.schemas | .. | objects | select(has("allOf") or has("oneOf"))] != []
    or [.components.schemas | .. | objects | select(has("anyOf")) | select((.anyOf | length) != 2 or .anyOf[1] != {"type": "null"})] != []
  then error("openapi.json's schemas hold a choice of shapes this filter doesn't know: see how the SDK should read it before generating it")
  else . end

# An address an answer holds is its own credential, which reads or opens what it names with no key:
# SealedCopyDownload's url reads the sealed copy, SigningSession's embed_url opens the signing page
# as its signer and DraftCreated's prepare_url opens the draft. scripts/generate.sh has each of the
# three models print it as *, so the step refuses a document whose answers hold an address anywhere
# else.
| [.components.schemas | to_entries[]
    | select("#/components/schemas/\(.key)" as $ref | $answered | index($ref) != null)
    | .key as $name
    | .value | paths(objects | .format? == "uri") | "\($name).\(map(tostring) | join("."))"]
  as $addresses
| if ($addresses | sort) != ["DraftCreated.properties.prepare_url.anyOf.0", "SealedCopyDownload.properties.url", "SigningSession.properties.embed_url.anyOf.0"] then
    error("openapi.json's answers hold an address other than the sealed copy's, the signing session's and the draft's: see which are credentials before generating it")
  else . end

# A value of a set, or a const, is read and sent as the string it is: an answer may gain a value
# within its version, which the SDK reads rather than refuses, and the API checks what a request
# sends. A member an answer gains is read and dropped, since the client's reader ignores a member it
# doesn't know, as scripts/generate.sh checks, so each schema stays closed as written.
| if [.components.schemas | .. | objects | select((.enum? | type) == "array" or has("const")) | select(.type != "string")] != [] then
    error("an enum or a const under openapi.json's schemas isn't on a string: see how the SDK should read it before generating it")
  else . end
| .components.schemas |= walk(if type == "object" and .type? == "string" then del(.enum, .const) else . end)

# The generator drops the description of a nullable member and keeps that of the schema inside it,
# so the description moves in. A nullable member is one the document writes as anyOf a schema and
# null.
| .components.schemas |= walk(
    if type == "object" and has("description") and (.anyOf? | type == "array")
    then .description as $text | .anyOf[0] += {description: $text} | del(.description)
    else . end)

# An integer the document lets pass 32 bits, such as a document's size in bytes, is a Long: the
# generator would make it an Int, which a size past 2 GiB doesn't fit.
| walk(
    if type == "object"
       and (.type? == "integer" or ((.type? | type) == "array" and (.type | index("integer")) != null))
       and (.maximum // 9007199254740991) > 2147483647 and (has("format") | not)
    then .format = "int64"
    else . end)
