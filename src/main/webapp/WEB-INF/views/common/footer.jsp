<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
    footer.jsp
    -----------------------------------------------------------------
    Closes the .zeal-content wrapper opened by each page and loads
    shared JavaScript (Bootstrap bundle + application scripts).
    Included at the bottom of every protected page.
    -----------------------------------------------------------------
--%>
    </div><!-- /.zeal-content -->

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
