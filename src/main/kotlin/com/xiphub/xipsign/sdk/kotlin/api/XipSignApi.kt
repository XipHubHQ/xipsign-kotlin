@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.api

import java.io.IOException
import okhttp3.Call
import okhttp3.HttpUrl

import com.xiphub.xipsign.sdk.kotlin.model.ApiError
import com.xiphub.xipsign.sdk.kotlin.model.Connection
import com.xiphub.xipsign.sdk.kotlin.model.ConvertDocument
import com.xiphub.xipsign.sdk.kotlin.model.ConvertedDocument
import com.xiphub.xipsign.sdk.kotlin.model.CreateDraft
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplate
import com.xiphub.xipsign.sdk.kotlin.model.CreateSigningSession
import com.xiphub.xipsign.sdk.kotlin.model.CreateWebhook
import com.xiphub.xipsign.sdk.kotlin.model.DraftCreated
import com.xiphub.xipsign.sdk.kotlin.model.Envelope
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeCreated
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopePage
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeVoided
import com.xiphub.xipsign.sdk.kotlin.model.SealedCopyDownload
import com.xiphub.xipsign.sdk.kotlin.model.SearchEnvelopes
import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequest
import com.xiphub.xipsign.sdk.kotlin.model.Signed
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequest
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestPage
import com.xiphub.xipsign.sdk.kotlin.model.SigningSession
import com.xiphub.xipsign.sdk.kotlin.model.WebhookCreated

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ApiClient
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ApiResponse
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.MultiValueMap
import com.xiphub.xipsign.sdk.kotlin.infrastructure.PartConfig
import com.xiphub.xipsign.sdk.kotlin.infrastructure.RequestConfig
import com.xiphub.xipsign.sdk.kotlin.infrastructure.RequestMethod
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ResponseType
import com.xiphub.xipsign.sdk.kotlin.infrastructure.Success
import com.xiphub.xipsign.sdk.kotlin.infrastructure.toMultiValue

class XipSignApi(basePath: kotlin.String = defaultBasePath, client: Call.Factory = ApiClient.defaultClient) : ApiClient(basePath, client) {
    companion object {
        @JvmStatic
        val defaultBasePath: String by lazy {
            System.getProperties().getProperty(ApiClient.baseUrlKey, "https://api.xipsign.com")
        }
    }

    /**
     * POST /document-conversions
     * Convert a document to a PDF
     * Turns a file into a PDF and answers it as an envelope's document, to send as documents[0] of the create request. The name's extension says the format, one of .doc .docx .docm .dot .dotx .dotm .rtf .txt .htm .html .wpd .xls .xlsx .xlsm .csv .ppt .pptx .pptm .pps .ppsx .pot .potx .jpg .jpeg .png .gif .bmp .tif .tiff, and the bytes must be of that kind. The file and the PDF are each at most 25 MiB, which the request and the answer hold as base64. The answer's name is the file's with .pdf in place of its extension. A request sent again converts again. The envelope's document is XipSign's copy of this PDF: place the fields by position on its pages.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun convertDocument(convertDocument: ConvertDocument) : ConvertedDocument = withContext(Dispatchers.IO) {
        val localVarResponse = convertDocumentWithHttpInfo(convertDocument = convertDocument)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as ConvertedDocument
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /document-conversions
     * Convert a document to a PDF
     * Turns a file into a PDF and answers it as an envelope's document, to send as documents[0] of the create request. The name's extension says the format, one of .doc .docx .docm .dot .dotx .dotm .rtf .txt .htm .html .wpd .xls .xlsx .xlsm .csv .ppt .pptx .pptm .pps .ppsx .pot .potx .jpg .jpeg .png .gif .bmp .tif .tiff, and the bytes must be of that kind. The file and the PDF are each at most 25 MiB, which the request and the answer hold as base64. The answer's name is the file's with .pdf in place of its extension. A request sent again converts again. The envelope's document is XipSign's copy of this PDF: place the fields by position on its pages.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun convertDocumentWithHttpInfo(convertDocument: ConvertDocument) : ApiResponse<ConvertedDocument?> = withContext(Dispatchers.IO) {
        val localVariableConfig = convertDocumentRequestConfig(convertDocument = convertDocument)

        return@withContext request<ConvertDocument, ConvertedDocument>(
            localVariableConfig
        )
    }

    fun convertDocumentRequestConfig(convertDocument: ConvertDocument) : RequestConfig<ConvertDocument> {
        val localVariableBody = convertDocument
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/document-conversions",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /drafts
     * Create a draft
     * Reads each document from its url once and keeps it: an https link on a public host, answering 200 with a PDF of at most 25 MiB whose SHA-256 is sha256. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. Send the person to prepare_url, which opens the draft in the web app for sender_email, signed in and a member of the key's org: the first time before expires_at, and for that person alone after. The envelope they send has the draft's id and the key's mode, so getEnvelope and getSealedCopy read it and the org's webhooks of that mode are told of it. An org's drafts are limited: past the limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, prepare_url null.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun createDraft(idempotencyKey: kotlin.String, createDraft: CreateDraft) : DraftCreated = withContext(Dispatchers.IO) {
        val localVarResponse = createDraftWithHttpInfo(idempotencyKey = idempotencyKey, createDraft = createDraft)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as DraftCreated
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /drafts
     * Create a draft
     * Reads each document from its url once and keeps it: an https link on a public host, answering 200 with a PDF of at most 25 MiB whose SHA-256 is sha256. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. Send the person to prepare_url, which opens the draft in the web app for sender_email, signed in and a member of the key's org: the first time before expires_at, and for that person alone after. The envelope they send has the draft's id and the key's mode, so getEnvelope and getSealedCopy read it and the org's webhooks of that mode are told of it. An org's drafts are limited: past the limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, prepare_url null.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun createDraftWithHttpInfo(idempotencyKey: kotlin.String, createDraft: CreateDraft) : ApiResponse<DraftCreated?> = withContext(Dispatchers.IO) {
        val localVariableConfig = createDraftRequestConfig(idempotencyKey = idempotencyKey, createDraft = createDraft)

        return@withContext request<CreateDraft, DraftCreated>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun createDraftRequestConfig(idempotencyKey: kotlin.String, createDraft: CreateDraft) : RequestConfig<CreateDraft> {
        val localVariableBody = createDraft
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/drafts",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /envelopes
     * Create an envelope
     * The document is at most 25 MiB, which the request holds as base64. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. A field with shown_when shows only while the checkbox it names, by its place in fields from 1, is checked where checked is true, or is not checked where checked is false: the checkbox is another field of the same recipient and has no shown_when of its own. A field that is not showing needs no value and is not in the sealed copy. A value given to a field that the sender's own checkbox keeps from ever showing answers invalid_request. A field of kind attachment asks its signer for one file, a PDF, JPG or PNG of at most 100 pages, in the words of its label where it has one, and an envelope holds at most 5 of them. The pages of each attached file follow the documents' in the sealed copy, before its certificate of completion. An org's envelopes are limited, and so are those to one address, counted for each recipient whose mail reaches it, the recipient's own and the host's of a signer in person: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun createEnvelope(idempotencyKey: kotlin.String, createEnvelope: CreateEnvelope) : EnvelopeCreated = withContext(Dispatchers.IO) {
        val localVarResponse = createEnvelopeWithHttpInfo(idempotencyKey = idempotencyKey, createEnvelope = createEnvelope)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as EnvelopeCreated
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /envelopes
     * Create an envelope
     * The document is at most 25 MiB, which the request holds as base64. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. A field with shown_when shows only while the checkbox it names, by its place in fields from 1, is checked where checked is true, or is not checked where checked is false: the checkbox is another field of the same recipient and has no shown_when of its own. A field that is not showing needs no value and is not in the sealed copy. A value given to a field that the sender's own checkbox keeps from ever showing answers invalid_request. A field of kind attachment asks its signer for one file, a PDF, JPG or PNG of at most 100 pages, in the words of its label where it has one, and an envelope holds at most 5 of them. The pages of each attached file follow the documents' in the sealed copy, before its certificate of completion. An org's envelopes are limited, and so are those to one address, counted for each recipient whose mail reaches it, the recipient's own and the host's of a signer in person: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun createEnvelopeWithHttpInfo(idempotencyKey: kotlin.String, createEnvelope: CreateEnvelope) : ApiResponse<EnvelopeCreated?> = withContext(Dispatchers.IO) {
        val localVariableConfig = createEnvelopeRequestConfig(idempotencyKey = idempotencyKey, createEnvelope = createEnvelope)

        return@withContext request<CreateEnvelope, EnvelopeCreated>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun createEnvelopeRequestConfig(idempotencyKey: kotlin.String, createEnvelope: CreateEnvelope) : RequestConfig<CreateEnvelope> {
        val localVariableBody = createEnvelope
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/envelopes",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /templates/{id}/envelopes
     * Create an envelope from a template
     * Creates an envelope from a template of the key's org, with the template's document, fields and signing order. recipients holds one person for each of the template's roles, in the template's order, and each signs, approves or gets a copy as the role in their place does. A role that signs in person takes its host's address in host_email, and no other role takes one. Any other template answers not_found. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun createEnvelopeFromTemplate(id: kotlin.String, idempotencyKey: kotlin.String, createEnvelopeFromTemplate: CreateEnvelopeFromTemplate) : EnvelopeCreated = withContext(Dispatchers.IO) {
        val localVarResponse = createEnvelopeFromTemplateWithHttpInfo(id = id, idempotencyKey = idempotencyKey, createEnvelopeFromTemplate = createEnvelopeFromTemplate)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as EnvelopeCreated
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /templates/{id}/envelopes
     * Create an envelope from a template
     * Creates an envelope from a template of the key's org, with the template's document, fields and signing order. recipients holds one person for each of the template's roles, in the template's order, and each signs, approves or gets a copy as the role in their place does. A role that signs in person takes its host's address in host_email, and no other role takes one. Any other template answers not_found. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun createEnvelopeFromTemplateWithHttpInfo(id: kotlin.String, idempotencyKey: kotlin.String, createEnvelopeFromTemplate: CreateEnvelopeFromTemplate) : ApiResponse<EnvelopeCreated?> = withContext(Dispatchers.IO) {
        val localVariableConfig = createEnvelopeFromTemplateRequestConfig(id = id, idempotencyKey = idempotencyKey, createEnvelopeFromTemplate = createEnvelopeFromTemplate)

        return@withContext request<CreateEnvelopeFromTemplate, EnvelopeCreated>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun createEnvelopeFromTemplateRequestConfig(id: kotlin.String, idempotencyKey: kotlin.String, createEnvelopeFromTemplate: CreateEnvelopeFromTemplate) : RequestConfig<CreateEnvelopeFromTemplate> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "createEnvelopeFromTemplate needs an id." }
        val localVariableBody = createEnvelopeFromTemplate
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/templates/{id}/envelopes".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /envelopes/{id}/signing-sessions
     * Create a signing session
     * Makes a session for a signer whose turn has come, in an envelope that is open, and answers with the embed_url to frame at origin: it opens once, until expires_at. A signer who signs in person, whose recipient names a host_email, has no signing session: the host's link opens their page, and the request answers invalid_request. At most 50 sessions are made for a signer in an envelope; past that, 409 conflict. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, embed_url null. At each end it shows, the frame posts {"type":"xipsign.signing.ended","session_id","envelope_id","outcome"} to window.parent, targeted at origin, with outcome one of signed, approved, declined, handed_off, expired, closed, not_your_turn, code_locked, gone, envelope_id null on gone. Check the message's origin and its source frame, and take the signed webhook as the outcome: the message carries no proof.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun createSigningSession(id: kotlin.String, idempotencyKey: kotlin.String, createSigningSession: CreateSigningSession) : SigningSession = withContext(Dispatchers.IO) {
        val localVarResponse = createSigningSessionWithHttpInfo(id = id, idempotencyKey = idempotencyKey, createSigningSession = createSigningSession)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as SigningSession
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /envelopes/{id}/signing-sessions
     * Create a signing session
     * Makes a session for a signer whose turn has come, in an envelope that is open, and answers with the embed_url to frame at origin: it opens once, until expires_at. A signer who signs in person, whose recipient names a host_email, has no signing session: the host's link opens their page, and the request answers invalid_request. At most 50 sessions are made for a signer in an envelope; past that, 409 conflict. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, embed_url null. At each end it shows, the frame posts {"type":"xipsign.signing.ended","session_id","envelope_id","outcome"} to window.parent, targeted at origin, with outcome one of signed, approved, declined, handed_off, expired, closed, not_your_turn, code_locked, gone, envelope_id null on gone. Check the message's origin and its source frame, and take the signed webhook as the outcome: the message carries no proof.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun createSigningSessionWithHttpInfo(id: kotlin.String, idempotencyKey: kotlin.String, createSigningSession: CreateSigningSession) : ApiResponse<SigningSession?> = withContext(Dispatchers.IO) {
        val localVariableConfig = createSigningSessionRequestConfig(id = id, idempotencyKey = idempotencyKey, createSigningSession = createSigningSession)

        return@withContext request<CreateSigningSession, SigningSession>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun createSigningSessionRequestConfig(id: kotlin.String, idempotencyKey: kotlin.String, createSigningSession: CreateSigningSession) : RequestConfig<CreateSigningSession> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "createSigningSession needs an id." }
        val localVariableBody = createSigningSession
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/envelopes/{id}/signing-sessions".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /webhooks
     * Add a webhook
     * Takes the access token of an app a person connected, never an API key. The webhook is sent the events it names, of the live envelopes of the organization the app was connected in. A person's app holds at most 50 webhooks; past that, 409 conflict. A webhook is removed when the app is disconnected or the person leaves the organization, and when its address answers 410. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, secret null.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun createWebhook(idempotencyKey: kotlin.String, createWebhook: CreateWebhook) : WebhookCreated = withContext(Dispatchers.IO) {
        val localVarResponse = createWebhookWithHttpInfo(idempotencyKey = idempotencyKey, createWebhook = createWebhook)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as WebhookCreated
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /webhooks
     * Add a webhook
     * Takes the access token of an app a person connected, never an API key. The webhook is sent the events it names, of the live envelopes of the organization the app was connected in. A person's app holds at most 50 webhooks; past that, 409 conflict. A webhook is removed when the app is disconnected or the person leaves the organization, and when its address answers 410. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, secret null.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun createWebhookWithHttpInfo(idempotencyKey: kotlin.String, createWebhook: CreateWebhook) : ApiResponse<WebhookCreated?> = withContext(Dispatchers.IO) {
        val localVariableConfig = createWebhookRequestConfig(idempotencyKey = idempotencyKey, createWebhook = createWebhook)

        return@withContext request<CreateWebhook, WebhookCreated>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun createWebhookRequestConfig(idempotencyKey: kotlin.String, createWebhook: CreateWebhook) : RequestConfig<CreateWebhook> {
        val localVariableBody = createWebhook
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/webhooks",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * DELETE /webhooks/{id}
     * Remove a webhook
     * Takes the access token of the app that added the webhook.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun deleteWebhook(id: kotlin.String) : Unit = withContext(Dispatchers.IO) {
        val localVarResponse = deleteWebhookWithHttpInfo(id = id)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> Unit
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * DELETE /webhooks/{id}
     * Remove a webhook
     * Takes the access token of the app that added the webhook.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun deleteWebhookWithHttpInfo(id: kotlin.String) : ApiResponse<Unit?> = withContext(Dispatchers.IO) {
        val localVariableConfig = deleteWebhookRequestConfig(id = id)

        return@withContext request<Unit, Unit>(
            localVariableConfig
        )
    }

    fun deleteWebhookRequestConfig(id: kotlin.String) : RequestConfig<Unit> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "deleteWebhook needs an id." }
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.DELETE,
            path = "/webhooks/{id}".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * GET /connection
     * Retrieve the connection
     * Takes the access token of an app a person connected, never an API key.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun getConnection() : Connection = withContext(Dispatchers.IO) {
        val localVarResponse = getConnectionWithHttpInfo()

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as Connection
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /connection
     * Retrieve the connection
     * Takes the access token of an app a person connected, never an API key.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun getConnectionWithHttpInfo() : ApiResponse<Connection?> = withContext(Dispatchers.IO) {
        val localVariableConfig = getConnectionRequestConfig()

        return@withContext request<Unit, Connection>(
            localVariableConfig
        )
    }

    fun getConnectionRequestConfig() : RequestConfig<Unit> {
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/connection",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * GET /envelopes/{id}
     * Retrieve an envelope
     * Reads an envelope of the key's org and environment. Any other envelope answers not_found. An envelope every signer has signed and every approver has approved is signed until its seal is made, and completed after; with a signer or an approver still to act it is sent. A recipient's status can end handed_off, where a signer or an approver passed their turn to another person: handed_off_to names that person, who is a recipient of their own with the same order, so two recipients can share one order, and an envelope can hold more recipients than the request that made it named. While it is signed, seal_failure holds the code and the time of the last try that did not finish, and is null before one fails and once it is completed; XipSign tries again. The codes: credential_unconfigured, no signing key is set for the environment of the envelope; signer_unavailable, the signing key did not answer; signer_certificate_invalid, the signing certificate cannot be used; timestamp_missing, no timestamp was given; timestamp_invalid, a timestamp given did not verify; signature_invalid, the signature did not verify; signature_too_large, the signature did not fit in the file; document_altered, the sealed file did not begin with the file sealed; document_unreadable, the document is not a readable PDF; document_missing, the stored document is missing or is not the one recorded; storage_unavailable, the document store did not answer; ledger_unverified, the envelope's record did not verify; fields_mismatch, a field's value is not the one the record holds; final_document_invalid, the final document cannot be drawn. Once it is completed, sealed_copy holds the size, the SHA-256 and the time of its sealed copy, and is null before.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun getEnvelope(id: kotlin.String) : Envelope = withContext(Dispatchers.IO) {
        val localVarResponse = getEnvelopeWithHttpInfo(id = id)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as Envelope
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /envelopes/{id}
     * Retrieve an envelope
     * Reads an envelope of the key's org and environment. Any other envelope answers not_found. An envelope every signer has signed and every approver has approved is signed until its seal is made, and completed after; with a signer or an approver still to act it is sent. A recipient's status can end handed_off, where a signer or an approver passed their turn to another person: handed_off_to names that person, who is a recipient of their own with the same order, so two recipients can share one order, and an envelope can hold more recipients than the request that made it named. While it is signed, seal_failure holds the code and the time of the last try that did not finish, and is null before one fails and once it is completed; XipSign tries again. The codes: credential_unconfigured, no signing key is set for the environment of the envelope; signer_unavailable, the signing key did not answer; signer_certificate_invalid, the signing certificate cannot be used; timestamp_missing, no timestamp was given; timestamp_invalid, a timestamp given did not verify; signature_invalid, the signature did not verify; signature_too_large, the signature did not fit in the file; document_altered, the sealed file did not begin with the file sealed; document_unreadable, the document is not a readable PDF; document_missing, the stored document is missing or is not the one recorded; storage_unavailable, the document store did not answer; ledger_unverified, the envelope's record did not verify; fields_mismatch, a field's value is not the one the record holds; final_document_invalid, the final document cannot be drawn. Once it is completed, sealed_copy holds the size, the SHA-256 and the time of its sealed copy, and is null before.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun getEnvelopeWithHttpInfo(id: kotlin.String) : ApiResponse<Envelope?> = withContext(Dispatchers.IO) {
        val localVariableConfig = getEnvelopeRequestConfig(id = id)

        return@withContext request<Unit, Envelope>(
            localVariableConfig
        )
    }

    fun getEnvelopeRequestConfig(id: kotlin.String) : RequestConfig<Unit> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "getEnvelope needs an id." }
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/envelopes/{id}".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * GET /envelopes/{id}/sealed-copy
     * Retrieve an envelope's sealed copy
     * Answers a link to download the sealed copy of a completed envelope of the key's org and environment, with its size_bytes and sha256, which the downloaded file is checked against. The file is one PDF: the signed document, then the pages of any file a signer attached, then its certificate of completion as its last pages. The link is good until expires_at and stops at once if the key is revoked. An envelope that is not completed answers conflict, and any other answers not_found.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun getSealedCopy(id: kotlin.String) : SealedCopyDownload = withContext(Dispatchers.IO) {
        val localVarResponse = getSealedCopyWithHttpInfo(id = id)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as SealedCopyDownload
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /envelopes/{id}/sealed-copy
     * Retrieve an envelope's sealed copy
     * Answers a link to download the sealed copy of a completed envelope of the key's org and environment, with its size_bytes and sha256, which the downloaded file is checked against. The file is one PDF: the signed document, then the pages of any file a signer attached, then its certificate of completion as its last pages. The link is good until expires_at and stops at once if the key is revoked. An envelope that is not completed answers conflict, and any other answers not_found.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun getSealedCopyWithHttpInfo(id: kotlin.String) : ApiResponse<SealedCopyDownload?> = withContext(Dispatchers.IO) {
        val localVariableConfig = getSealedCopyRequestConfig(id = id)

        return@withContext request<Unit, SealedCopyDownload>(
            localVariableConfig
        )
    }

    fun getSealedCopyRequestConfig(id: kotlin.String) : RequestConfig<Unit> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "getSealedCopy needs an id." }
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/envelopes/{id}/sealed-copy".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * GET /signing-requests/{id}
     * Retrieve an envelope waiting on the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them. Reads one with its documents and the fields the person fills; any other envelope answers not_found. Its filled member holds what the sender and the signers who have signed already filled in on the documents, a signature or initials given as the signer's name and a hash, and an attached file by its name alone. The linked files do not show these, so show them to the person before they sign; the envelope's ledger records them as shown through the app. A field the sender tied to a checkbox of the person's with shown_when, whose field_id is the checkbox's field ID, shows only while that checkbox is checked where checked is true, or is not checked where checked is false: a field that does not show takes no entry. Each document has a link on the files host, and reading its bytes through the link is recorded in the envelope's ledger as a view made through the app, naming the app and the limit.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun getSigningRequest(id: kotlin.String) : SigningRequest = withContext(Dispatchers.IO) {
        val localVarResponse = getSigningRequestWithHttpInfo(id = id)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as SigningRequest
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /signing-requests/{id}
     * Retrieve an envelope waiting on the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them. Reads one with its documents and the fields the person fills; any other envelope answers not_found. Its filled member holds what the sender and the signers who have signed already filled in on the documents, a signature or initials given as the signer's name and a hash, and an attached file by its name alone. The linked files do not show these, so show them to the person before they sign; the envelope's ledger records them as shown through the app. A field the sender tied to a checkbox of the person's with shown_when, whose field_id is the checkbox's field ID, shows only while that checkbox is checked where checked is true, or is not checked where checked is false: a field that does not show takes no entry. Each document has a link on the files host, and reading its bytes through the link is recorded in the envelope's ledger as a view made through the app, naming the app and the limit.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun getSigningRequestWithHttpInfo(id: kotlin.String) : ApiResponse<SigningRequest?> = withContext(Dispatchers.IO) {
        val localVariableConfig = getSigningRequestRequestConfig(id = id)

        return@withContext request<Unit, SigningRequest>(
            localVariableConfig
        )
    }

    fun getSigningRequestRequestConfig(id: kotlin.String) : RequestConfig<Unit> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "getSigningRequest needs an id." }
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/signing-requests/{id}".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * enum for parameter state
     */
     enum class StateListEnvelopes(val value: kotlin.String) {
         @SerialName(value = "waiting") WAITING("waiting"),
         @SerialName(value = "completed") COMPLETED("completed"),
         @SerialName(value = "declined") DECLINED("declined"),
         @SerialName(value = "expired") EXPIRED("expired"),
         @SerialName(value = "canceled") CANCELED("canceled");

        override fun toString(): kotlin.String = "$value"
     }

    /**
     * GET /envelopes
     * List envelopes
     * Lists the envelopes of the key's org and environment. Newest first, 20 a page where limit is not sent. starting_after takes a page's next_cursor and ending_before its previous_cursor, with the same state and search.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun listEnvelopes(state: StateListEnvelopes? = null, startingAfter: kotlin.String? = null, endingBefore: kotlin.String? = null, limit: kotlin.Int? = 20) : EnvelopePage = withContext(Dispatchers.IO) {
        val localVarResponse = listEnvelopesWithHttpInfo(state = state, startingAfter = startingAfter, endingBefore = endingBefore, limit = limit)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as EnvelopePage
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /envelopes
     * List envelopes
     * Lists the envelopes of the key's org and environment. Newest first, 20 a page where limit is not sent. starting_after takes a page's next_cursor and ending_before its previous_cursor, with the same state and search.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun listEnvelopesWithHttpInfo(state: StateListEnvelopes?, startingAfter: kotlin.String?, endingBefore: kotlin.String?, limit: kotlin.Int?) : ApiResponse<EnvelopePage?> = withContext(Dispatchers.IO) {
        val localVariableConfig = listEnvelopesRequestConfig(state = state, startingAfter = startingAfter, endingBefore = endingBefore, limit = limit)

        return@withContext request<Unit, EnvelopePage>(
            localVariableConfig
        )
    }

    fun listEnvelopesRequestConfig(state: StateListEnvelopes?, startingAfter: kotlin.String?, endingBefore: kotlin.String?, limit: kotlin.Int?) : RequestConfig<Unit> {
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf<kotlin.String, kotlin.collections.List<kotlin.String>>()
            .apply {
                if (state != null) {
                    put("state", listOf(state.value))
                }
                if (startingAfter != null) {
                    put("starting_after", listOf(startingAfter.toString()))
                }
                if (endingBefore != null) {
                    put("ending_before", listOf(endingBefore.toString()))
                }
                if (limit != null) {
                    put("limit", listOf(limit.toString()))
                }
            }
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/envelopes",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * GET /signing-requests
     * List the envelopes waiting on the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun listSigningRequests(startingAfter: kotlin.String? = null, endingBefore: kotlin.String? = null, limit: kotlin.Int? = 20) : SigningRequestPage = withContext(Dispatchers.IO) {
        val localVarResponse = listSigningRequestsWithHttpInfo(startingAfter = startingAfter, endingBefore = endingBefore, limit = limit)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as SigningRequestPage
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * GET /signing-requests
     * List the envelopes waiting on the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun listSigningRequestsWithHttpInfo(startingAfter: kotlin.String?, endingBefore: kotlin.String?, limit: kotlin.Int?) : ApiResponse<SigningRequestPage?> = withContext(Dispatchers.IO) {
        val localVariableConfig = listSigningRequestsRequestConfig(startingAfter = startingAfter, endingBefore = endingBefore, limit = limit)

        return@withContext request<Unit, SigningRequestPage>(
            localVariableConfig
        )
    }

    fun listSigningRequestsRequestConfig(startingAfter: kotlin.String?, endingBefore: kotlin.String?, limit: kotlin.Int?) : RequestConfig<Unit> {
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf<kotlin.String, kotlin.collections.List<kotlin.String>>()
            .apply {
                if (startingAfter != null) {
                    put("starting_after", listOf(startingAfter.toString()))
                }
                if (endingBefore != null) {
                    put("ending_before", listOf(endingBefore.toString()))
                }
                if (limit != null) {
                    put("limit", listOf(limit.toString()))
                }
            }
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.GET,
            path = "/signing-requests",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /envelopes/search
     * Search envelopes
     * Finds the envelopes of the key's org and environment whose title, or a recipient's name or email address, holds q, in any case. Newest first, 20 a page where limit is not sent. starting_after takes a page's next_cursor and ending_before its previous_cursor, with the same state and search.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun searchEnvelopes(searchEnvelopes: SearchEnvelopes) : EnvelopePage = withContext(Dispatchers.IO) {
        val localVarResponse = searchEnvelopesWithHttpInfo(searchEnvelopes = searchEnvelopes)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as EnvelopePage
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /envelopes/search
     * Search envelopes
     * Finds the envelopes of the key's org and environment whose title, or a recipient's name or email address, holds q, in any case. Newest first, 20 a page where limit is not sent. starting_after takes a page's next_cursor and ending_before its previous_cursor, with the same state and search.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun searchEnvelopesWithHttpInfo(searchEnvelopes: SearchEnvelopes) : ApiResponse<EnvelopePage?> = withContext(Dispatchers.IO) {
        val localVariableConfig = searchEnvelopesRequestConfig(searchEnvelopes = searchEnvelopes)

        return@withContext request<SearchEnvelopes, EnvelopePage>(
            localVariableConfig
        )
    }

    fun searchEnvelopesRequestConfig(searchEnvelopes: SearchEnvelopes) : RequestConfig<SearchEnvelopes> {
        val localVariableBody = searchEnvelopes
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/envelopes/search",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /signing-requests/{id}/sign
     * Sign the envelope as the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them. Signs the person's turn on one: XipSign types the name the sender gave the recipient as the signature, and as the initials where the envelope has an initials field, so no mark is sent. Exactly one of instruction and reference is required: the text of what the person told the app, or the app's own reference to it, which the record keeps with the app and the limit. An envelope that is not the person's to sign now answers not_found, a name the typed signature cannot draw answers mark_invalid, a field the person must fill and the request leaves empty answers field_value_required, and an entry that does not fit its field answers field_entry_invalid, each recording nothing. A field the sender tied to a checkbox of the person's with shown_when, whose field_id is the checkbox's field ID, shows only while that checkbox is checked where checked is true, or is not checked where checked is false: a field that does not show needs no value, and an entry for one answers field_entry_invalid. A field of kind attachment takes its file on XipSign's page alone, so a turn where one shows is signed there: the request answers field_value_required, recording nothing. A request sent again within 24 hours with the same Idempotency-Key is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun signSigningRequest(id: kotlin.String, idempotencyKey: kotlin.String, signSigningRequest: SignSigningRequest) : Signed = withContext(Dispatchers.IO) {
        val localVarResponse = signSigningRequestWithHttpInfo(id = id, idempotencyKey = idempotencyKey, signSigningRequest = signSigningRequest)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as Signed
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /signing-requests/{id}/sign
     * Sign the envelope as the person
     * Takes the access token of an app a person connected, never an API key, and answers only while the app holds a signing limit the person approved: without one, 403 signing_limit_required. The envelopes are those sent to the address the person proved when they approved the limit, from any sender, that are open and wait on the person's signature now. An envelope whose org asks for an emailed code is not among them. Signs the person's turn on one: XipSign types the name the sender gave the recipient as the signature, and as the initials where the envelope has an initials field, so no mark is sent. Exactly one of instruction and reference is required: the text of what the person told the app, or the app's own reference to it, which the record keeps with the app and the limit. An envelope that is not the person's to sign now answers not_found, a name the typed signature cannot draw answers mark_invalid, a field the person must fill and the request leaves empty answers field_value_required, and an entry that does not fit its field answers field_entry_invalid, each recording nothing. A field the sender tied to a checkbox of the person's with shown_when, whose field_id is the checkbox's field ID, shows only while that checkbox is checked where checked is true, or is not checked where checked is false: a field that does not show needs no value, and an entry for one answers field_entry_invalid. A field of kind attachment takes its file on XipSign's page alone, so a turn where one shows is signed there: the request answers field_value_required, recording nothing. A request sent again within 24 hours with the same Idempotency-Key is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun signSigningRequestWithHttpInfo(id: kotlin.String, idempotencyKey: kotlin.String, signSigningRequest: SignSigningRequest) : ApiResponse<Signed?> = withContext(Dispatchers.IO) {
        val localVariableConfig = signSigningRequestRequestConfig(id = id, idempotencyKey = idempotencyKey, signSigningRequest = signSigningRequest)

        return@withContext request<SignSigningRequest, Signed>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun signSigningRequestRequestConfig(id: kotlin.String, idempotencyKey: kotlin.String, signSigningRequest: SignSigningRequest) : RequestConfig<SignSigningRequest> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "signSigningRequest needs an id." }
        val localVariableBody = signSigningRequest
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Content-Type"] = "application/json"
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/signing-requests/{id}/sign".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }

    /**
     * POST /envelopes/{id}/void
     * Void an envelope
     * A request sent again within 24 hours with the same Idempotency-Key is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     * @throws ClientException If the API returns a client error response
     * @throws ServerException If the API returns a server error response
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class, ClientException::class, ServerException::class)
    suspend fun voidEnvelope(id: kotlin.String, idempotencyKey: kotlin.String) : EnvelopeVoided = withContext(Dispatchers.IO) {
        val localVarResponse = voidEnvelopeWithHttpInfo(id = id, idempotencyKey = idempotencyKey)

        return@withContext when (localVarResponse.responseType) {
            ResponseType.Success -> (localVarResponse as Success<*>).data as EnvelopeVoided
            ResponseType.Informational -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.Redirection -> throw com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer(localVarResponse.statusCode)
            ResponseType.ClientError -> {
                val localVarError = localVarResponse as ClientError<*>
                throw ClientException("Client error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
            ResponseType.ServerError -> {
                val localVarError = localVarResponse as ServerError<*>
                throw ServerException("Server error : ${localVarError.statusCode} ${localVarError.message.orEmpty()}", localVarError.statusCode, localVarResponse)
            }
        }
    }

    /**
     * POST /envelopes/{id}/void
     * Void an envelope
     * A request sent again within 24 hours with the same Idempotency-Key is answered with the first response and its X-Request-Id.
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     * @throws IllegalStateException If the request is not correctly configured
     * @throws IOException If no answer came whole in the call's time
     * @throws com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer If the answer can't be read
     */
    @Suppress("UNCHECKED_CAST")
    @Throws(IllegalStateException::class, IOException::class, com.xiphub.xipsign.sdk.kotlin.UnreadableAnswer::class)
    suspend fun voidEnvelopeWithHttpInfo(id: kotlin.String, idempotencyKey: kotlin.String) : ApiResponse<EnvelopeVoided?> = withContext(Dispatchers.IO) {
        val localVariableConfig = voidEnvelopeRequestConfig(id = id, idempotencyKey = idempotencyKey)

        return@withContext request<Unit, EnvelopeVoided>(
            localVariableConfig
        )
    }

    /**
     * @param idempotencyKey A key you make for this request, at most 255 characters.
     */
    fun voidEnvelopeRequestConfig(id: kotlin.String, idempotencyKey: kotlin.String) : RequestConfig<Unit> {
        // An id the path would read as another path, empty, . or .., is sent nowhere.
        require(!encodeURIComponent(id).matches(Regex("\\.{0,2}"))) { "voidEnvelope needs an id." }
        val localVariableBody = null
        val localVariableQuery: MultiValueMap = mutableMapOf()
        val localVariableHeaders: MutableMap<String, String> = mutableMapOf()
        idempotencyKey.apply { localVariableHeaders["Idempotency-Key"] = this.toString() }
        localVariableHeaders["Accept"] = "application/json"

        return RequestConfig(
            method = RequestMethod.POST,
            path = "/envelopes/{id}/void".replace("{"+"id"+"}", encodeURIComponent(id.toString())),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
            body = localVariableBody
        )
    }


    private fun encodeURIComponent(uriComponent: kotlin.String): kotlin.String =
        HttpUrl.Builder().scheme("http").host("localhost").addPathSegment(uriComponent).build().encodedPathSegments[0]
}
