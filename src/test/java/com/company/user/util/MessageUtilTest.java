package com.company.user.util;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class MessageUtilTest {

    @Test
    void testGetMessage() {
        MessageSource messageSource = Mockito.mock(MessageSource.class);
        MessageUtil messageUtil = new MessageUtil(messageSource);

        String code = "msg.login.successful";
        String expectedMessage = "Login successful";

        when(messageSource.getMessage(code, null, LocaleContextHolder.getLocale()))
                .thenReturn(expectedMessage);

        String result = messageUtil.getMessage(code);

        assertEquals(expectedMessage, result);
    }
}

