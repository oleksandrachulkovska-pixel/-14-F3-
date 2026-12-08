package ua.edu.lab.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ua.edu.lab.model.Record;
import ua.edu.lab.service.RecordService;
import ua.edu.lab.service.SubscriptionStatistics;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/records")
public class RecordServlet extends HttpServlet {

    private final RecordService service = new RecordService();

    private final ObjectMapper mapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json; charset=UTF-8");

        try {
            String stats = req.getParameter("stats");

            if ("true".equalsIgnoreCase(stats)) {
                List<Record> records = service.getAll();
                mapper.writeValue(resp.getWriter(),
                        new SubscriptionStatistics(records));
                return;
            }

            String idText = req.getParameter("id");

            if (idText != null) {
                Record record = service.getById(Integer.parseInt(idText));

                if (record == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    mapper.writeValue(resp.getWriter(),
                            Map.of("error", "Підписку не знайдено"));
                } else {
                    mapper.writeValue(resp.getWriter(), record);
                }

            } else {
                mapper.writeValue(resp.getWriter(), service.getAll());
            }

        } catch (IllegalArgumentException e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(),
                    Map.of("error", e.getMessage()));

        } catch (RuntimeException e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(),
                    Map.of("error", "Помилка сервера або бази даних"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        handleJson(req, resp, "POST");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        handleJson(req, resp, "PUT");
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json; charset=UTF-8");

        try {
            int id = Integer.parseInt(req.getParameter("id"));

            boolean deleted = service.delete(id);

            resp.setStatus(deleted
                    ? HttpServletResponse.SC_OK
                    : HttpServletResponse.SC_NOT_FOUND);

            mapper.writeValue(resp.getWriter(),
                    Map.of("deleted", deleted));

        } catch (Exception e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(),
                    Map.of("error", "Некоректний ID"));
        }
    }

    private void handleJson(HttpServletRequest req,
                            HttpServletResponse resp,
                            String method) throws IOException {

        resp.setContentType("application/json; charset=UTF-8");

        try {
            Record record =
                    mapper.readValue(req.getInputStream(), Record.class);

            if ("POST".equals(method)) {

                Record saved = service.add(record);

                resp.setStatus(HttpServletResponse.SC_CREATED);
                mapper.writeValue(resp.getWriter(), saved);

            } else {

                boolean updated = service.update(record);

                if (!updated) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                }

                mapper.writeValue(resp.getWriter(),
                        Map.of("updated", updated));
            }

        } catch (IllegalArgumentException e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(),
                    Map.of("error", e.getMessage()));

        } catch (Exception e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(),
                    Map.of("error", "Некоректний JSON або дані"));
        }
    }
}