package com.vuecart.auth_service.util;

public class ExceptionSanitizer {

	public static String sanitize(Exception ex) {

		// Domain exceptions → safe to expose
		if (ex instanceof RuntimeException) {
			return ex.getMessage();
		}

		// Unknown exceptions → generic message
		return "Operation failed due to internal error";
	}
}
