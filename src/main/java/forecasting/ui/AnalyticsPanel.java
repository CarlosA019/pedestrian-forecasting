package forecasting.ui;

import forecasting.evaluation.ForecastAnalytics;
import forecasting.evaluation.ForecastAnalytics.Summary;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;

public class AnalyticsPanel extends JPanel {

    private static final Color CARD_COLOR = new Color(222, 225, 230);
    private static final Color TEXT_COLOR = new Color(40, 44, 52);

    private final JLabel windowStats = new JLabel();
    private final JLabel pedestrianStats = new JLabel();
    private final JLabel overallStats = new JLabel();

    public AnalyticsPanel() {

        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(365, 540));

        setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 10));
        setOpaque(false);

        JLabel heading = new JLabel("Forecast Analytics");
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));

        add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(3, 1, 0, 8));
        cards.setOpaque(false);

        cards.add(createCard(windowStats));
        cards.add(createCard(pedestrianStats));
        cards.add(createCard(overallStats));

        add(cards, BorderLayout.CENTER);

        JLabel legend = new JLabel(
                "CV = Constant velocity | LR = Linear regression");

        legend.setFont(new Font("SansSerif", Font.PLAIN, 10));

        add(legend, BorderLayout.SOUTH);
    }

    private JPanel createCard(JLabel stats) {

        JPanel card = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics graphics) {

                super.paintComponent(graphics);

                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g.setColor(CARD_COLOR);

                g.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        28, 28);

                g.dispose();
            }
        };

        card.setOpaque(false);

        card.setBorder(
                BorderFactory.createEmptyBorder(8, 14, 8, 14));

        stats.setFont(new Font("SansSerif", Font.PLAIN, 11));
        stats.setForeground(TEXT_COLOR);
        stats.setVerticalAlignment(SwingConstants.CENTER);

        card.add(stats, BorderLayout.CENTER);

        return card;
    }

    public void showWindow(Summary summary) {

        windowStats.setText(
                formatSummary("Current Window", summary, false));
    }

    public void showPedestrian(int id, Summary summary) {

        pedestrianStats.setText(
                formatSummary("Pedestrian " + id, summary, true));
    }

    public void showOverall(Summary summary) {

        overallStats.setText(
                formatSummary("Overall Performance", summary, true));
    }

    private String formatSummary(
            String title, Summary s, boolean aggregate) {

        StringBuilder html = new StringBuilder("<html>");

        html.append("<b>").append(title).append("</b>");

        html.append(" &nbsp; | &nbsp; ")
                .append(s.windows()).append(" window(s)<br>");

        html.append(comparisonLine(
                "ADE", s.cvADE(), s.regressionADE()));

        html.append("<br>");

        html.append(comparisonLine(
                "FDE", s.cvFDE(), s.regressionFDE()));

        html.append("<table width='300' cellspacing='0' cellpadding='0'>");

        html.append("<tr><td>Metric</td>")
                .append("<td align='right'><font color='#C2410C'>CV</font></td>")
                .append("<td align='right'><font color='#7E22CE'>LR</font></td></tr>");

        html.append(row("ADE (cm)",
                s.cvADE() * 100,
                s.regressionADE() * 100, "%.1f"));

        html.append(row("FDE (cm)",
                s.cvFDE() * 100,
                s.regressionFDE() * 100, "%.1f"));

        html.append(row("Within 0.5 m",
                s.cvHalfMeterRate(),
                s.regressionHalfMeterRate(), "%.1f%%"));

        html.append(row("Within 1 m",
                s.cvOneMeterRate(),
                s.regressionOneMeterRate(), "%.1f%%"));

        html.append("</table>");

        if (aggregate) {

            html.append(String.format(Locale.US,
                    "ADE wins: LR %.1f%% | CV %.1f%% | Ties %.1f%%",
                    s.regressionWinRate(),
                    s.cvWinRate(),
                    s.tieRate()));
        }

        html.append("</html>");

        return html.toString();
    }

    private String comparisonLine(
            String metric, double cv, double lr) {

        String color;

        if (Math.abs(cv - lr) <= 1e-9) {
            color = "#555555";
        } else if (lr < cv) {
            color = "#15803D";
        } else {
            color = "#C2410C";
        }

        return "<font color='" + color + "'><b>"
                + metric + ": "
                + ForecastAnalytics.comparison(cv, lr)
                + "</b></font>";
    }

    private String row(
            String name, double cv, double lr, String format) {

        if (name.equals("ADE (cm)") || name.equals("FDE (cm)")) {
            return "<tr><td><b>" + name + "</b></td>"
                    + "<td align='right'><font color='#C2410C'><b>"
                    + String.format(Locale.US, format, cv)
                    + "</b></font></td>"
                    + "<td align='right'><font color='#7E22CE'><b>"
                    + String.format(Locale.US, format, lr)
                    + "</b></font></td></tr>";
        }

        return "<tr><td>" + name + "</td>"
                + "<td align='right'><font color='#C2410C'>"
                + String.format(Locale.US, format, cv)
                + "</font></td>"
                + "<td align='right'><font color='#7E22CE'>"
                + String.format(Locale.US, format, lr)
                + "</font></td></tr>";
    }
}
