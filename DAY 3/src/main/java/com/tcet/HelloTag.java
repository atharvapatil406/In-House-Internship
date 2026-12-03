package com.tcet;

import java.io.IOException;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

/**
 * Custom Java Tag Handler extending SimpleTagSupport (Exercise 8 / Section 8.3).
 */
public class HelloTag extends SimpleTagSupport {

    @Override
    public void doTag() throws JspException, IOException {
        getJspContext().getOut().write(
            "<div class=\"tag-output api-tag\">"
            + "<strong>Hello Students! Welcome to JSP.</strong>"
            + "<span>Thakur College of Engineering &amp; Technology (TCET) — Java Tag Extension API</span>"
            + "</div>"
        );
    }
}
