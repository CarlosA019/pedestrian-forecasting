package forecasting.ui;

import forecasting.domain.Observation;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TrajectoryPanel extends JPanel {

    private List<Observation> history = List.of();
    private List<Observation> actual = List.of();
    private List<Observation> constantVelocity = List.of();
    private List<Observation> regression = List.of();

    private double minX, maxX, minY, maxY;
    private double scale;
    private double offsetX, offsetY;

    private static final int PADDING = 65;

    private static final Color OBSERVED = new Color(37, 99, 235);
    private static final Color ACTUAL = new Color(22, 163, 74);
    private static final Color VELOCITY = new Color(234, 88, 12);
    private static final Color REGRESSION = new Color(147, 51, 234);

    public TrajectoryPanel() {
        setPreferredSize(new Dimension(800, 500));
        setBackground(Color.WHITE);
    }

    public void setTrajectories(
            List<Observation> history,
            List<Observation> actual,
            List<Observation> constantVelocity,
            List<Observation> regression) {

        this.history = List.copyOf(history);
        this.actual = List.copyOf(actual);
        this.constantVelocity = List.copyOf(constantVelocity);
        this.regression = List.copyOf(regression);

        repaint();
    }

    private void calculateBounds() {

        List<Observation> all = new ArrayList<>();

        all.addAll(history);
        all.addAll(actual);
        all.addAll(constantVelocity);
        all.addAll(regression);

        minX = Double.POSITIVE_INFINITY;
        maxX = Double.NEGATIVE_INFINITY;
        minY = Double.POSITIVE_INFINITY;
        maxY = Double.NEGATIVE_INFINITY;

        for (Observation point : all) {
            minX = Math.min(minX, point.x());
            maxX = Math.max(maxX, point.x());
            minY = Math.min(minY, point.y());
            maxY = Math.max(maxY, point.y());
        }

        minX -= 0.5;
        maxX += 0.5;
        minY -= 0.5;
        maxY += 0.5;

        double rangeX = maxX - minX;
        double rangeY = maxY - minY;

        double availableWidth = getWidth() - 2.0 * PADDING;
        double availableHeight = getHeight() - 2.0 * PADDING;

        scale = Math.min(
                availableWidth / rangeX,
                availableHeight / rangeY
        );

        offsetX = PADDING
                + (availableWidth - rangeX * scale) / 2;

        offsetY = PADDING
                + (availableHeight - rangeY * scale) / 2;
    }

    private int screenX(double x) {
        return (int) Math.round(
                offsetX + (x - minX) * scale);
    }

    private int screenY(double y) {
        return (int) Math.round(
                getHeight() - offsetY - (y - minY) * scale);
    }

    private void drawGrid(Graphics2D g) {

        int left = PADDING;
        int right = getWidth() - PADDING;
        int top = PADDING;
        int bottom = getHeight() - PADDING;

        g.setColor(new Color(248, 250, 252));
        g.fillRect(left, top, right - left, bottom - top);

        double step = 1.0;

        while (step * scale < 35) {
            step *= 2;
        }

        double visibleMinX =
                minX + (left - offsetX) / scale;

        double visibleMaxX =
                minX + (right - offsetX) / scale;

        double visibleMinY =
                minY + (getHeight() - offsetY - bottom) / scale;

        double visibleMaxY =
                minY + (getHeight() - offsetY - top) / scale;

        g.setStroke(new BasicStroke(1f));

        for (double x = Math.ceil(visibleMinX / step) * step;
             x <= visibleMaxX; x += step) {

            int px = screenX(x);

            g.setColor(new Color(220, 225, 230));
            g.drawLine(px, top, px, bottom);

            g.setColor(Color.GRAY);

            String label = String.format("%.0f", x);

            g.drawString(label,
                    px - g.getFontMetrics().stringWidth(label) / 2,
                    bottom + 18);
        }

        for (double y = Math.ceil(visibleMinY / step) * step;
             y <= visibleMaxY; y += step) {

            int py = screenY(y);

            g.setColor(new Color(220, 225, 230));
            g.drawLine(left, py, right, py);

            g.setColor(Color.GRAY);

            String label = String.format("%.0f", y);

            g.drawString(label,
                    left - g.getFontMetrics().stringWidth(label) - 8,
                    py + 4);
        }

        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(left, top, right - left, bottom - top);
    }

    private void drawArrow(Graphics2D g,
                           Observation from,
                           Observation to,
                           Color color) {

        int x1 = screenX(from.x());
        int y1 = screenY(from.y());

        int x2 = screenX(to.x());
        int y2 = screenY(to.y());

        double dx = x2 - x1;
        double dy = y2 - y1;

        if (Math.hypot(dx, dy) < 8) {
            return;
        }

        double angle = Math.atan2(dy, dx);

        int length = 12;
        double spread = Math.PI / 6;

        int ax = (int) Math.round(
                x2 - length * Math.cos(angle - spread));

        int ay = (int) Math.round(
                y2 - length * Math.sin(angle - spread));

        int bx = (int) Math.round(
                x2 - length * Math.cos(angle + spread));

        int by = (int) Math.round(
                y2 - length * Math.sin(angle + spread));

        g.setColor(color);
        g.setStroke(new BasicStroke(2f));

        g.fillPolygon(
                new int[]{x2, ax, bx},
                new int[]{y2, ay, by},
                3
        );
    }

    private void drawPath(Graphics2D g,
                          List<Observation> points,
                          Color color,
                          boolean dashed) {

        g.setColor(color);

        if (dashed) {
            g.setStroke(new BasicStroke(
                    2.5f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND, 10f,
                    new float[]{8f, 5f}, 0f));
        } else {
            g.setStroke(new BasicStroke(2.5f));
        }

        for (int i = 0; i < points.size(); i++) {

            Observation current = points.get(i);

            int x = screenX(current.x());
            int y = screenY(current.y());

            g.fillOval(x - 3, y - 3, 6, 6);

            if (i > 0) {
                Observation previous = points.get(i - 1);

                g.drawLine(
                        screenX(previous.x()),
                        screenY(previous.y()),
                        x, y
                );
            }
        }

        if (points.size() >= 2) {
            drawArrow(g,
                    points.get(points.size() - 2),
                    points.get(points.size() - 1),
                    color);
        }
    }

    private void drawLabel(Graphics2D g,
                           Observation point,
                           String label,
                           Color color,
                           int verticalOffset) {

        g.setFont(new Font("SansSerif", Font.BOLD, 12));

        int width = g.getFontMetrics().stringWidth(label);

        int x = screenX(point.x()) - width / 2;

        x = Math.max(5,
                Math.min(x, getWidth() - width - 5));

        int y = screenY(point.y()) + verticalOffset;

        y = Math.max(15, Math.min(y, getHeight() - 5));

        g.setColor(Color.WHITE);
        g.fillRoundRect(x - 4, y - 13,
                width + 8, 18, 6, 6);

        g.setColor(color);
        g.drawString(label, x, y);
    }

    private List<Observation> connectToHistory(
            List<Observation> future) {

        List<Observation> connected = new ArrayList<>();

        connected.add(history.get(history.size() - 1));
        connected.addAll(future);

        return connected;
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        if (history.isEmpty()
                || getWidth() <= 2 * PADDING
                || getHeight() <= 2 * PADDING) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        calculateBounds();
        drawGrid(g);

        drawPath(g, history, OBSERVED, false);

        drawPath(g, connectToHistory(constantVelocity),
                VELOCITY, true);

        drawPath(g, connectToHistory(regression),
                REGRESSION, true);

        drawPath(g, connectToHistory(actual),
                ACTUAL, false);

        Observation first = history.get(0);
        Observation last = history.get(history.size() - 1);

        g.setColor(Color.BLACK);
        g.fillOval(screenX(last.x()) - 5,
                screenY(last.y()) - 5, 10, 10);

        drawLabel(g, first, "Start (-2s)", OBSERVED, 24);
        drawLabel(g, last, "Present (0s)", Color.BLACK, -16);

        if (!actual.isEmpty()) {
            drawLabel(g,
                    actual.get(actual.size() - 1),
                    "Actual (+2s)", ACTUAL, 24);
        }

        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));

        g.drawString("X position (meters)",
                getWidth() / 2 - 60, getHeight() - 15);

        g.drawString("Y position (meters)", 10, 20);

        g.drawString(String.format(
                "Top-down view | Scale: %.1f pixels/m",
                scale), PADDING, 40);

        g.dispose();
    }
}
