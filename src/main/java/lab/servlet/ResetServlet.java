package lab.servlet;

import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lab.util.Flash;
import lab.util.UploadStore;

/** Xoá toàn bộ file đã upload của một level để chạy demo lại từ đầu. */
@WebServlet("/reset")
public class ResetServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int n = LevelPageServlet.parseLevel(req.getParameter("n"));
        try {
            if (n == 5) {
                UploadStore.resetSecure();
            } else {
                UploadStore.resetWeb(getServletContext(), n);
            }
            Flash.ok(req.getSession(), "Đã xoá toàn bộ file của Level " + n + ".");
        } catch (IOException e) {
            Flash.error(req.getSession(), "Không xoá được: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=" + n);
    }
}
