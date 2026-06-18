package com.mycompany.pbl.controller;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ConcurrentModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CustomErrorControllerTest {

    @Test
    void errorStatuses() {
        CustomErrorController controller = new CustomErrorController();
        ConcurrentModel model = new ConcurrentModel();

        MockHttpServletRequest notFound = new MockHttpServletRequest();
        notFound.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
        assertEquals("error", controller.handleError(notFound, model));
        assertEquals(404, model.getAttribute("status"));
        assertNotNull(model.getAttribute("message"));

        model = new ConcurrentModel();
        MockHttpServletRequest methodNotAllowed = new MockHttpServletRequest();
        methodNotAllowed.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 405);
        controller.handleError(methodNotAllowed, model);
        assertEquals(405, model.getAttribute("status"));

        model = new ConcurrentModel();
        MockHttpServletRequest serverError = new MockHttpServletRequest();
        serverError.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
        controller.handleError(serverError, model);
        assertEquals(500, model.getAttribute("status"));

        model = new ConcurrentModel();
        MockHttpServletRequest badCode = new MockHttpServletRequest();
        badCode.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, "not-a-number");
        controller.handleError(badCode, model);
        assertEquals(500, model.getAttribute("status"));
    }
}
