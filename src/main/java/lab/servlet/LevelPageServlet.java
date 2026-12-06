package lab.servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lab.model.LevelInfo;
import lab.util.FileView;
import lab.util.Flash;
import lab.util.UploadStore;

/** Trang của từng level: form upload + danh sách file ("đọc file") + gợi ý tấn công. */
@WebServlet("/level")
public class LevelPageServlet extends HttpServlet {

    static int parseLevel(String s) {
        try {
            int n = Integer.parseInt(s);
            return (n >= 1 && n <= 5) ? n : 1;
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int n = parseLevel(req.getParameter("n"));
        String base = req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort()
                + req.getContextPath();

        List<FileView> files;
        try {
            files = (n == 5) ? UploadStore.listSecure(getServletContext())
                             : UploadStore.listWeb(getServletContext(), n);
        } catch (IOException e) {
            files = Collections.emptyList();
            Flash.error(req.getSession(), "Không đọc được thư mục upload: " + e.getMessage());
        }

        req.setAttribute("level", LevelInfo.get(n, base));
        req.setAttribute("levels", LevelInfo.all());
        req.setAttribute("files", files);
        req.setAttribute("flash", Flash.take(req.getSession()));
        req.setAttribute("base", base);
        req.getRequestDispatcher("/WEB-INF/views/level.jsp").forward(req, resp);
    }
}
