package com.upi.transactionhistory.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class AccountPrincipal extends User {

    private final String accountId;
    private final String displayName;

    public AccountPrincipal(String username, String password, String accountId, String displayName) {
        this(username, password, accountId, displayName, AuthorityUtils.createAuthorityList("ROLE_USER"));
    }

    private AccountPrincipal(String username, String password, String accountId, String displayName,
                             Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.accountId = accountId;
        this.displayName = displayName;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getDisplayName() {
        return displayName;
    }
}
