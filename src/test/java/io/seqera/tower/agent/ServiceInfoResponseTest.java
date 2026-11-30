/*
 * Copyright 2021-2026, Seqera.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.seqera.tower.agent;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.client.HttpClient;
import io.micronaut.runtime.server.EmbeddedServer;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.seqera.tower.agent.model.ServiceInfoResponse;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tower's service-info response carries more fields than the agent models, and new
 * ones are added over time, so reading it must ignore properties the agent does not know.
 */
@MicronautTest
class ServiceInfoResponseTest {

    @Controller("/test")
    static class TowerStub {

        @Get("/service-info")
        @Produces(MediaType.APPLICATION_JSON)
        String serviceInfo() {
            return """
                    {"serviceInfo": {"version": "26.4.0", "apiVersion": "1.120.0", "commitId": "abc1234",
                     "authTypes": ["github"], "notYetModelled": {"nested": true}},
                     "alsoUnknown": 1}
                    """;
        }
    }

    @Inject
    EmbeddedServer server;

    @Inject
    HttpClient httpClient;

    @Test
    void readsServiceInfoIgnoringUnknownProperties() {
        HttpRequest<?> request = HttpRequest.GET(server.getURI().resolve("/test/service-info"));

        ServiceInfoResponse response = httpClient.toBlocking().retrieve(request, ServiceInfoResponse.class);

        Assertions.assertEquals("1.120.0", response.getServiceInfo().getApiVersion());
        Assertions.assertEquals("26.4.0", response.getServiceInfo().getVersion());
    }

}
