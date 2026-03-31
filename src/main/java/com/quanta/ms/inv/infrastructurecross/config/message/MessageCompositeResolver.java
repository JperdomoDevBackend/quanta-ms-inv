package com.quanta.ms.inv.infrastructurecross.config.message;

import com.quanta.common.config.message.MessageCommonResolver;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class MessageCompositeResolver {

    private final MessageSource coreMessageSource;
    private final MessageCommonResolver commonResolver;

    public MessageCompositeResolver(
            @Qualifier("messageSource") MessageSource coreMessageSource,
            MessageCommonResolver commonResolver) {
        this.coreMessageSource = coreMessageSource;
        this.commonResolver = commonResolver;
    }

    public String get(String code, Object... args) {
        try {
            return coreMessageSource.getMessage(code, args, LocaleContextHolder.getLocale());
        } catch (Exception ex) {
            return commonResolver.get(code, args);
        }
    }
}
