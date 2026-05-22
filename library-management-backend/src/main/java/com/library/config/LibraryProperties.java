package com.library.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "library.issue")
@Getter
@Setter
public class LibraryProperties {

    // Default number of days a book can be borrowed
    private int defaultLoanDays = 14;

    // Maximum books a member can have issued at once
    private int maxBooksPerMember = 5;
}
