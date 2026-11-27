package com.magioli.recipesharing.audit;

import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorAwareImpl")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        String userEmail = userAuth.email();
        return Optional.of(userEmail);
    }
}
