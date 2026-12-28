package com.hhrcore.api_spring.utils.error;

import java.util.Map;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

@Component
class ApiErrorAttributes extends DefaultErrorAttributes {

	@Override
	public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
		Map<String, Object> attributes = super.getErrorAttributes(request, options);
		if (attributes.get("status") instanceof Integer status && status >= 100 && status <= 999) {
			String description = ApiExceptionHandler.defaultError(HttpStatusCode.valueOf(status)).message();
			attributes.put("error", description);
			if (attributes.containsKey("message")) {
				attributes.put("message", description);
			}
		}

		return attributes;
	}
}
