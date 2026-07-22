package com.zeal.edumanager.util;

/**
 * PaginationUtil
 * -----------------------------------------------------------------------
 * Encapsulates pagination math so every module (Candidate, Faculty,
 * Course, Batch, Exam, Enquiry) computes page offsets and page counts
 * the same way.
 * <p>
 * Typical use in a Servlet:
 * <pre>{@code
 * int page = PaginationUtil.parsePage(request.getParameter("page"));
 * int offset = PaginationUtil.getOffset(page, PaginationUtil.DEFAULT_PAGE_SIZE);
 * List<Candidate> pageData = dao.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
 * int totalPages = PaginationUtil.getTotalPages(dao.countAll(), PaginationUtil.DEFAULT_PAGE_SIZE);
 * }</pre>
 * -----------------------------------------------------------------------
 */
public final class PaginationUtil {

    /** Default number of records shown per page across all modules. */
    public static final int DEFAULT_PAGE_SIZE = 10;

    private PaginationUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Safely parses the "page" request parameter, defaulting to 1 and
     * never allowing a value below 1.
     *
     * @param pageParam the raw "page" request parameter, may be null
     * @return a valid, 1-indexed page number
     */
    public static int parsePage(String pageParam) {
        int page = 1;
        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageParam.trim());
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException ignored) {
                page = 1;
            }
        }
        return page;
    }

    /**
     * Computes the SQL OFFSET for a given 1-indexed page and page size.
     *
     * @param page     the 1-indexed page number
     * @param pageSize the number of records per page
     * @return the zero-based row offset
     */
    public static int getOffset(int page, int pageSize) {
        return (page - 1) * pageSize;
    }

    /**
     * Computes the total number of pages needed to display the given
     * number of records.
     *
     * @param totalRecords the total number of matching records
     * @param pageSize     the number of records per page
     * @return the total page count, minimum 1
     */
    public static int getTotalPages(int totalRecords, int pageSize) {
        if (totalRecords <= 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalRecords / pageSize);
    }
}
