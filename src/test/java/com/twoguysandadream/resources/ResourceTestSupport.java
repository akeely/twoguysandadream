package com.twoguysandadream.resources;

import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

final class ResourceTestSupport {

    private ResourceTestSupport() {}

    /**
     * MockMvc for a single resource, without the security filters. The authentication principal resolves to null.
     */
    static MockMvc mockMvc(Object resource) {

        return MockMvcBuilders.standaloneSetup(resource)
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();
    }
}
