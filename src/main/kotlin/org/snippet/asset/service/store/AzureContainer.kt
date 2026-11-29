package org.snippet.asset.service.store

import com.azure.core.http.policy.HttpLogDetailLevel
import com.azure.core.http.policy.HttpLogOptions
import com.azure.storage.blob.BlobServiceClientBuilder
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AzureContainer @Autowired constructor(val builder: BlobServiceClientBuilder) {

    /**
     * Level of detail for the storage requests/responses the Azure SDK logs
     * (NONE, BASIC, HEADERS, BODY, BODY_AND_HEADERS). Overridable with AZURE_HTTP_LOG_LEVEL.
     * Authorization is never logged: the SDK redacts every header outside its allow-list.
     */
    @Bean
    fun createObjectStore(
        @Value("\${asset.azure.http-log-level:BODY_AND_HEADERS}") logLevel: HttpLogDetailLevel
    ): ObjectStore {
        val client = builder
            .httpLogOptions(HttpLogOptions().setLogLevel(logLevel))
            .buildAsyncClient()
        return AzureObjectStore(client)
    }
}
