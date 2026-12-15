package gov.epa.ccte.api.chemical.web.rest;

import java.util.Set;

public class PaginationConstants {

    private PaginationConstants() {
        throw new UnsupportedOperationException("static class, don't instantiate");
    }

    public static final int MAX_PAGE_SIZE = 1000;
    public static final String MAX_PAGE_SIZE_STR = "" + MAX_PAGE_SIZE;
    public static final int DEFAULT_PAGE_SIZE = 200;
    public static final String DEFAULT_PAGE_SIZE_STR = "" + DEFAULT_PAGE_SIZE;

    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "dtxsid");

}
