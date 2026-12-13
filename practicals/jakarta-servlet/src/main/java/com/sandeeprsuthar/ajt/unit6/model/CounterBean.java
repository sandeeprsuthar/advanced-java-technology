package com.sandeeprsuthar.ajt.unit6.model;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * S10 - A simple JavaBean used to show the three variable scopes:
 * one instance in request scope, one in session scope, one in application scope.
 * AtomicInteger keeps the counter correct when many requests run at the same time.
 *
 * @author sandeeprsuthar
 */
public class CounterBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String scope;
    private final AtomicInteger count = new AtomicInteger();
    private final long createdAt = System.currentTimeMillis();

    public CounterBean() { this("unknown"); }

    public CounterBean(String scope) { this.scope = scope; }

    public int increment() { return count.incrementAndGet(); }
    public int getCount() { return count.get(); }
    public String getScope() { return scope; }
    public long getCreatedAt() { return createdAt; }
}
