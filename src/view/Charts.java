package view;

import java.awt.Color;
import java.awt.Dimension;
import java.util.Map;
import javax.swing.JComponent;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

public final class Charts {

    private Charts() {
    }

    public static JComponent facilityChart(
            Map<String, Integer> counts) {

        DefaultCategoryDataset dataset =
            new DefaultCategoryDataset();

        counts.forEach((facility, total) ->
            dataset.addValue(total, "Bookings", facility)
        );

        JFreeChart chart = ChartFactory.createBarChart(
            "Confirmed Bookings by Facility",
            "Sports Facility",
            "Total Bookings",
            dataset,
            PlotOrientation.HORIZONTAL,
            false,
            true,
            false
        );

        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 228, 235));
        plot.setOutlineVisible(false);

        NumberAxis axis = (NumberAxis) plot.getRangeAxis();
        axis.setStandardTickUnits(
            NumberAxis.createIntegerTickUnits()
        );

        BarRenderer renderer =
            (BarRenderer) plot.getRenderer();

        renderer.setSeriesPaint(0, new Color(0, 117, 105));
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);

        ChartPanel chartPanel = new ChartPanel(chart);

        int height = Math.max(400, counts.size() * 35 + 100);

        chartPanel.setPreferredSize(
            new Dimension(800, height)
        );

        chartPanel.setMaximumDrawHeight(height);

        System.out.println("JFreeChart loaded successfully!");

        return chartPanel;
    }
}
