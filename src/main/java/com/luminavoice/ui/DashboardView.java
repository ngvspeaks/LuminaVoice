package com.luminavoice.ui;

import com.luminavoice.service.CallStreamingService;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import jakarta.annotation.security.PermitAll;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

@Route("")
public class DashboardView extends VerticalLayout {

    private final CallStreamingService streamingService;
    private final VerticalLayout transcriptContainer;
    private final Div trustMeter;
    private final Span trustScoreLabel;

    private Disposable transcriptSubscription;
    private Disposable scoreSubscription;

    public DashboardView(CallStreamingService streamingService) {
        this.streamingService = streamingService;

        addClassName("dashboard-view");
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("LuminaVoice Call Assistant");
        title.getStyle().set("margin-bottom", "20px");
        add(title);

        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setSizeFull();

        // Left Panel: Transcript
        transcriptContainer = new VerticalLayout();
        transcriptContainer.addClassName("transcript-panel");
        transcriptContainer.setHeight("100%");
        transcriptContainer.setWidth("60%");
        transcriptContainer.getStyle()
                .set("background-color", "#1e1e1e")
                .set("border-radius", "8px")
                .set("overflow-y", "auto")
                .set("padding", "20px")
                .set("color", "#ffffff")
                .set("font-family", "monospace");

        Span transcriptHeader = new Span("LIVE TRANSCRIPT");
        transcriptHeader.getStyle().set("color", "#888").set("font-size", "0.8em");
        transcriptContainer.add(transcriptHeader);

        // Right Panel: Analysis
        VerticalLayout analysisPanel = new VerticalLayout();
        analysisPanel.setWidth("40%");
        analysisPanel.setSpacing(true);

        trustMeter = new Div();
        trustMeter.setHeight("30px");
        trustMeter.setWidth("100%");
        trustMeter.getStyle()
                .set("border-radius", "15px")
                .set("background", "linear-gradient(to right, #ff4d4d 0%, #ffcc00 50%, #00cc66 100%)")
                .set("position", "relative")
                .set("overflow", "hidden");

        trustScoreLabel = new Span("Trust Score: Initializing...");
        trustScoreLabel.getStyle().set("font-weight", "bold");

        analysisPanel.add(new Span("REAL-TIME TRUST ANALYSIS"), trustScoreLabel, trustMeter);

        // Graph Panel
        Div graphContainer = new Div();
        graphContainer.setId("network-graph");
        graphContainer.setSizeFull();
        graphContainer.getStyle()
                .set("background-color", "#252525")
                .set("border-radius", "8px")
                .set("border", "1px solid #444");

        analysisPanel.add(new Span("NEO4J NETWORK CONNECTIONS"), graphContainer);
        analysisPanel.setFlexGrow(1, graphContainer);

        mainLayout.add(transcriptContainer, analysisPanel);
        add(mainLayout);
        setFlexGrow(1, mainLayout);

        // Load Vis.js and Initialize Graph
        UI.getCurrent().getPage().addJavaScript("https://unpkg.com/vis-network/standalone/umd/vis-network.min.js");
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        UI ui = attachEvent.getUI();

        // Initialize Graph after JS is loaded
        ui.getPage().executeJs(
                "const container = document.getElementById('network-graph');" +
                        "const data = {" +
                        "  nodes: new vis.DataSet([" +
                        "    {id: 1, label: 'Caller (You)', color: '#00cc66', shape: 'dot', size: 25}," +
                        "    {id: 2, label: 'Contact A', color: '#3399ff'}," +
                        "    {id: 3, label: 'Contact B', color: '#3399ff'}," +
                        "    {id: 4, label: 'Suspicious Entity', color: '#ff4d4d', shape: 'diamond'}," +
                        "    {id: 5, label: 'Scam Center', color: '#990000', shape: 'square'}" +
                        "  ])," +
                        "  edges: new vis.DataSet([" +
                        "    {from: 1, to: 2}," +
                        "    {from: 1, to: 3}," +
                        "    {from: 2, to: 4}," +
                        "    {from: 4, to: 5}" +
                        "  ])" +
                        "};" +
                        "const options = {" +
                        "  nodes: { font: { color: '#ffffff' }, borderWidth: 2 }," +
                        "  edges: { color: '#666', width: 2 }," +
                        "  physics: { enabled: true }" +
                        "};" +
                        "new vis.Network(container, data, options);");

        // Subscribe to transcript updates
        transcriptSubscription = streamingService.getTranscriptStream().subscribe(text -> {
            ui.access(() -> {
                Span segment = new Span(text + " ");
                transcriptContainer.add(segment);
                ui.getPage().executeJs("$0.scrollTop = $0.scrollHeight", transcriptContainer.getElement());
            });
        });

        // Subscribe to trust score updates
        scoreSubscription = streamingService.getTrustScoreStream().subscribe(score -> {
            ui.access(() -> {
                trustScoreLabel.setText("Trust Score: " + score + "%");
                updateMeterColor(score);
            });
        });
    }

    private void updateMeterColor(int score) {
        String color;
        if (score < 40)
            color = "#ff4d4d"; // Red
        else if (score < 70)
            color = "#ffcc00"; // Yellow
        else
            color = "#00cc66"; // Green

        trustScoreLabel.getStyle().set("color", color);
        // Update a small pointer or indicator in the gradient if desired,
        // but for now we'll just change label color.
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        super.onDetach(detachEvent);
        if (transcriptSubscription != null)
            transcriptSubscription.dispose();
        if (scoreSubscription != null)
            scoreSubscription.dispose();
    }
}
