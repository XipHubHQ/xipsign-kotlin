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
import com.xiphub.xipsign.sdk.kotlin.model.ConvertDocument
import com.xiphub.xipsign.sdk.kotlin.model.ConvertedDocument
import com.xiphub.xipsign.sdk.kotlin.model.CreateDraft
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplate
import com.xiphub.xipsign.sdk.kotlin.model.CreateSigningSession
import com.xiphub.xipsign.sdk.kotlin.model.DraftCreated
import com.xiphub.xipsign.sdk.kotlin.model.Envelope
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeCreated
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopePage
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeVoided
import com.xiphub.xipsign.sdk.kotlin.model.SealedCopyDownload
import com.xiphub.xipsign.sdk.kotlin.model.SearchEnvelopes
import com.xiphub.xipsign.sdk.kotlin.model.SigningSession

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
     * The document is at most 25 MiB, which the request holds as base64. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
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
     * The document is at most 25 MiB, which the request holds as base64. XipSign keeps its own copy of the document, which the signer is shown and which is sealed: the envelope's documents give that copy's size_bytes and sha256. A document is at most 2000 pages. One XipSign does not take answers invalid_request, whose details give its place as document and a reason: unreadable, signed, too_many_pages. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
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
     * Creates an envelope from a template of the key's org, with the template's document, fields and signing order. recipients holds one person for each of the template's roles, in the template's order, and each signs or gets a copy as the role in their place does. Any other template answers not_found. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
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
     * Creates an envelope from a template of the key's org, with the template's document, fields and signing order. recipients holds one person for each of the template's roles, in the template's order, and each signs or gets a copy as the role in their place does. Any other template answers not_found. An org's envelopes are limited, and so are those to one recipient's address: past a limit the answer is rate_limit_exceeded, with Retry-After. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id.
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
     * Makes a session for a signer whose turn has come, in an envelope that is open, and answers with the embed_url to frame at origin: it opens once, until expires_at. At most 50 sessions are made for a signer in an envelope; past that, 409 conflict. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, embed_url null. At each end it shows, the frame posts {"type":"xipsign.signing.ended","session_id","envelope_id","outcome"} to window.parent, targeted at origin, with outcome one of signed, declined, expired, closed, not_your_turn, code_locked, gone, envelope_id null on gone. Check the message's origin and its source frame, and take the signed webhook as the outcome: the message carries no proof.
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
     * Makes a session for a signer whose turn has come, in an envelope that is open, and answers with the embed_url to frame at origin: it opens once, until expires_at. At most 50 sessions are made for a signer in an envelope; past that, 409 conflict. A request sent again within 24 hours with the same Idempotency-Key and body is answered with the first response and its X-Request-Id, embed_url null. At each end it shows, the frame posts {"type":"xipsign.signing.ended","session_id","envelope_id","outcome"} to window.parent, targeted at origin, with outcome one of signed, declined, expired, closed, not_your_turn, code_locked, gone, envelope_id null on gone. Check the message's origin and its source frame, and take the signed webhook as the outcome: the message carries no proof.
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
     * GET /envelopes/{id}
     * Retrieve an envelope
     * Reads an envelope of the key's org and environment. Any other envelope answers not_found. An envelope every signer has signed is signed until its seal is made, and completed after. While it is signed, seal_failure holds the code and the time of the last try that did not finish, and is null before one fails and once it is completed; XipSign tries again. The codes: credential_unconfigured, no signing key is set for the environment of the envelope; signer_unavailable, the signing key did not answer; signer_certificate_invalid, the signing certificate cannot be used; timestamp_missing, no timestamp was given; timestamp_invalid, a timestamp given did not verify; signature_invalid, the signature did not verify; signature_too_large, the signature did not fit in the file; document_altered, the sealed file did not begin with the file sealed; document_unreadable, the document is not a readable PDF; document_missing, the stored document is missing or is not the one recorded; storage_unavailable, the document store did not answer; ledger_unverified, the envelope's record did not verify; fields_mismatch, a field's value is not the one the record holds; final_document_invalid, the final document cannot be drawn. Once it is completed, sealed_copy holds the size, the SHA-256 and the time of its sealed copy, and is null before.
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
     * Reads an envelope of the key's org and environment. Any other envelope answers not_found. An envelope every signer has signed is signed until its seal is made, and completed after. While it is signed, seal_failure holds the code and the time of the last try that did not finish, and is null before one fails and once it is completed; XipSign tries again. The codes: credential_unconfigured, no signing key is set for the environment of the envelope; signer_unavailable, the signing key did not answer; signer_certificate_invalid, the signing certificate cannot be used; timestamp_missing, no timestamp was given; timestamp_invalid, a timestamp given did not verify; signature_invalid, the signature did not verify; signature_too_large, the signature did not fit in the file; document_altered, the sealed file did not begin with the file sealed; document_unreadable, the document is not a readable PDF; document_missing, the stored document is missing or is not the one recorded; storage_unavailable, the document store did not answer; ledger_unverified, the envelope's record did not verify; fields_mismatch, a field's value is not the one the record holds; final_document_invalid, the final document cannot be drawn. Once it is completed, sealed_copy holds the size, the SHA-256 and the time of its sealed copy, and is null before.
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
     * Answers a link to download the sealed copy of a completed envelope of the key's org and environment, with its size_bytes and sha256, which the downloaded file is checked against. The file is one PDF: the signed document with its certificate of completion as its last pages. The link is good until expires_at and stops at once if the key is revoked. An envelope that is not completed answers conflict, and any other answers not_found.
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
     * Answers a link to download the sealed copy of a completed envelope of the key's org and environment, with its size_bytes and sha256, which the downloaded file is checked against. The file is one PDF: the signed document with its certificate of completion as its last pages. The link is good until expires_at and stops at once if the key is revoked. An envelope that is not completed answers conflict, and any other answers not_found.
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
