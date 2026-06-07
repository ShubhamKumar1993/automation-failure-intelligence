package failureintelligence;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class SimpleDashboardGenerator {

    public static void generateDashboardHtml() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File dataFile = new File(folderPath + "/dashboard-data.json");
            String dashboardData = Files.readString(dataFile.toPath());

            String html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Failure Intelligence Dashboard</title>
                        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

                        <style>
                            body {
                                font-family: 'Segoe UI', Arial, sans-serif;
                                background: linear-gradient(135deg, #eef2ff, #f8fafc);
                                margin: 0;
                                color: #111827;
                            }

                            .header {
                                background: linear-gradient(90deg, #0f172a, #1e3a8a, #312e81);
                                color: white;
                                padding: 28px 36px;
                                box-shadow: 0 6px 18px rgba(15, 23, 42, 0.25);
                            }

                            .header h1 {
                                margin: 0;
                                font-size: 30px;
                            }

                            .header p {
                                margin: 8px 0 0;
                                opacity: 0.85;
                            }

                            .container {
                                padding: 28px;
                            }

                            .metrics {
                                display: grid;
                                grid-template-columns: repeat(3, 1fr);
                                gap: 22px;
                                margin-bottom: 24px;
                            }

                            .metric {
                                color: white;
                                padding: 24px;
                                border-radius: 20px;
                                box-shadow: 0 14px 30px rgba(15, 23, 42, 0.18);
                            }

                            .metric:nth-child(1) {
                                background: linear-gradient(135deg, #2563eb, #7c3aed);
                            }

                            .metric:nth-child(2) {
                                background: linear-gradient(135deg, #f97316, #ef4444);
                            }

                            .metric:nth-child(3) {
                                background: linear-gradient(135deg, #059669, #0ea5e9);
                            }

                            .metric h3 {
                                margin: 0;
                                font-size: 15px;
                                opacity: 0.9;
                            }

                            .metric-value {
                                font-size: 42px;
                                font-weight: 800;
                                margin-top: 10px;
                            }

                            .charts {
                                display: grid;
                                grid-template-columns: 1fr 1fr;
                                gap: 24px;
                                margin-bottom: 24px;
                            }

                            .card {
                                background: rgba(255,255,255,0.96);
                                padding: 24px;
                                border-radius: 20px;
                                box-shadow: 0 10px 28px rgba(15, 23, 42, 0.10);
                                border: 1px solid #e5e7eb;
                                margin-bottom: 24px;
                            }

                            .card h3 {
                                margin-top: 0;
                                color: #111827;
                            }

                            canvas {
                                max-height: 320px;
                            }

                            table {
                                width: 100%;
                                border-collapse: collapse;
                                overflow: hidden;
                                border-radius: 14px;
                            }

                            th {
                                background: #0f172a;
                                color: white;
                                padding: 14px;
                                text-align: left;
                                font-size: 14px;
                            }

                            td {
                                padding: 13px;
                                border-bottom: 1px solid #e5e7eb;
                                font-size: 14px;
                            }

                            tr:hover {
                                background: #f1f5f9;
                            }

                            .badge {
                                background: linear-gradient(135deg, #ede9fe, #dbeafe);
                                color: #5b21b6;
                                padding: 6px 11px;
                                border-radius: 999px;
                                font-size: 12px;
                                font-weight: 700;
                            }

                            .risk-low {
                                background: #dcfce7;
                                color: #166534;
                            }

                            .risk-medium {
                                background: #fef3c7;
                                color: #92400e;
                            }

                            .risk-high {
                                background: #fee2e2;
                                color: #991b1b;
                            }

                            pre {
                                background: #0f172a;
                                color: #e5e7eb;
                                padding: 16px;
                                border-radius: 12px;
                                overflow-x: auto;
                                white-space: pre-wrap;
                            }

                            .ai-card {
                                border-left: 5px solid #7c3aed;
                            }
                        </style>
                    </head>

                    <body>

                        <div class="header">
                            <h1>Failure Intelligence Dashboard</h1>
                            <p>Current execution failure insights with AI recommendations</p>
                        </div>

                        <div class="container">

                            <div class="metrics">
                                <div class="metric">
                                    <h3>Total Failures</h3>
                                    <div class="metric-value" id="totalFailures">0</div>
                                </div>

                                <div class="metric">
                                    <h3>Exception Types</h3>
                                    <div class="metric-value" id="exceptionTypes">0</div>
                                </div>

                                <div class="metric">
                                    <h3>Categories</h3>
                                    <div class="metric-value" id="categories">0</div>
                                </div>
                            </div>

                            <div class="charts">
                                <div class="card">
                                    <h3>Failures by Exception Type</h3>
                                    <canvas id="exceptionChart"></canvas>
                                </div>

                                <div class="card">
                                    <h3>Failures by Category</h3>
                                    <canvas id="categoryChart"></canvas>
                                </div>
                            </div>

                            <div class="card">
                                <h3>Historical Failure Trend</h3>
                                <canvas id="trendChart"></canvas>
                            </div>

                            <div class="card">
                                <h3>Top Failed Tests</h3>
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Test Name</th>
                                            <th>Class</th>
                                            <th>Method</th>
                                            <th>Exception</th>
                                            <th>Category</th>
                                            <th>Confidence</th>
                                        </tr>
                                    </thead>
                                    <tbody id="failedTestsTable"></tbody>
                                </table>
                            </div>

                            <div class="card">
                                <h3>AI Recommendations</h3>
                                <div id="aiRecommendations"></div>

                                <h3>Raw AI Analysis</h3>
                                <pre id="aiAnalysis"></pre>
                            </div>

                        </div>

                        <script>
                            const data = __DASHBOARD_DATA__;

                            document.getElementById('totalFailures').innerText =
                                data.summary?.totalFailures || 0;

                            document.getElementById('exceptionTypes').innerText =
                                Object.keys(data.summary?.exceptionCount || {}).length;

                            document.getElementById('categories').innerText =
                                Object.keys(data.summary?.categoryCount || {}).length;

                            document.getElementById('aiAnalysis').innerText =
                                JSON.stringify(data.aiAnalysis || {}, null, 2);

                            new Chart(document.getElementById('exceptionChart'), {
                                type: 'bar',
                                data: {
                                    labels: Object.keys(data.summary?.exceptionCount || {}),
                                    datasets: [{
                                        label: 'Exception Count',
                                        data: Object.values(data.summary?.exceptionCount || {}),
                                        backgroundColor: [
                                            '#3b82f6',
                                            '#ef4444',
                                            '#f97316',
                                            '#22c55e',
                                            '#8b5cf6',
                                            '#ec4899',
                                            '#14b8a6'
                                        ],
                                        borderRadius: 8
                                    }]
                                },
                                options: {
                                    responsive: true,
                                    maintainAspectRatio: false,
                                    plugins: {
                                        legend: { display: false }
                                    },
                                    scales: {
                                        x: {
                                            title: {
                                                display: true,
                                                text: 'Exception Type',
                                                font: {
                                                    size: 13,
                                                    weight: 'bold'
                                                }
                                            }
                                        },
                                        y: {
                                            beginAtZero: true,
                                            title: {
                                                display: true,
                                                text: 'Failure Count',
                                                font: {
                                                    size: 13,
                                                    weight: 'bold'
                                                }
                                            },
                                            ticks: {
                                                precision: 0
                                            }
                                        }
                                    }
                                }
                            });

                            new Chart(document.getElementById('categoryChart'), {
                                type: 'pie',
                                data: {
                                    labels: Object.keys(data.summary?.categoryCount || {}),
                                    datasets: [{
                                        label: 'Category Count',
                                        data: Object.values(data.summary?.categoryCount || {}),
                                        backgroundColor: [
                                            '#2563eb',
                                            '#16a34a',
                                            '#f97316',
                                            '#dc2626',
                                            '#7c3aed',
                                            '#0891b2',
                                            '#db2777'
                                        ],
                                        borderWidth: 2
                                    }]
                                },
                                options: {
                                    responsive: true,
                                    maintainAspectRatio: false
                                }
                            });

                            new Chart(document.getElementById('trendChart'), {
                                type: 'line',
                                data: {
                                    labels: (data.historicalTrend || []).map(item => item.runName),
                                    datasets: [{
                                        label: 'Total Failures',
                                        data: (data.historicalTrend || []).map(item => item.totalFailures),
                                        borderColor: '#2563eb',
                                        backgroundColor: 'rgba(37, 99, 235, 0.15)',
                                        fill: true,
                                        tension: 0.4,
                                        pointRadius: 5,
                                        pointBackgroundColor: '#2563eb'
                                    }]
                                },
                                options: {
                                    responsive: true,
                                    maintainAspectRatio: false,
                                    scales: {
                                        x: {
                                            title: {
                                                display: true,
                                                text: 'Execution Date',
                                                font: {
                                                    size: 13,
                                                    weight: 'bold'
                                                }
                                            }
                                        },
                                        y: {
                                            beginAtZero: true,
                                            title: {
                                                display: true,
                                                text: 'Total Failures',
                                                font: {
                                                    size: 13,
                                                    weight: 'bold'
                                                }
                                            },
                                            ticks: {
                                                precision: 0
                                            }
                                        }
                                    }
                                }
                            });

                            const tableBody = document.getElementById('failedTestsTable');

                            if ((data.topFailedTests || []).length === 0) {
                                tableBody.innerHTML =
                                    '<tr><td colspan="6">No failed tests found</td></tr>';
                            } else {
                                (data.topFailedTests || []).forEach(test => {
                                    const row = document.createElement('tr');

                                    row.innerHTML = `
                                        <td>${test.testName || ''}</td>
                                        <td>${test.className || ''}</td>
                                        <td>${test.methodName || ''}</td>
                                        <td><span class="badge">${test.exceptionType || ''}</span></td>
                                        <td>${test.category || ''}</td>
                                        <td>${test.confidence || ''}</td>
                                    `;

                                    tableBody.appendChild(row);
                                });
                            }

                            const aiContainer = document.getElementById('aiRecommendations');
                            const recommendations = data.aiAnalysis?.recommendations || [];

                            if (recommendations.length === 0) {
                                aiContainer.innerHTML = '<p>No AI recommendations available.</p>';
                            } else {
                                let html = '';

                                if (data.aiAnalysis?.overallRootCause) {
                                    html += `
                                        <div class="card ai-card">
                                            <h3>Overall Root Cause</h3>
                                            <p>${data.aiAnalysis.overallRootCause}</p>
                                        </div>
                                    `;
                                }

                                recommendations.forEach(rec => {
                                    const risk = (rec.riskLevel || 'MEDIUM').toLowerCase();

                                    html += `
                                        <div class="card ai-card">
                                            <h3>${rec.category || 'Recommendation'}</h3>
                                            <p><b>Root Cause:</b> ${rec.rootCause || ''}</p>
                                            <p><b>Suggested Fix:</b> ${rec.suggestedFix || ''}</p>
                                            <p><b>Confidence:</b> ${rec.confidence || ''}</p>
                                            <p><b>Auto Fix Safe:</b> ${rec.autoFixSafe}</p>
                                            <p>
                                                <b>Risk Level:</b>
                                                <span class="badge risk-${risk}">
                                                    ${rec.riskLevel || 'MEDIUM'}
                                                </span>
                                            </p>
                                        </div>
                                    `;
                                });

                                aiContainer.innerHTML = html;
                            }
                        </script>
                    </body>
                    </html>
                    """;

            html = html.replace(
                    "__DASHBOARD_DATA__",
                    dashboardData
            );

            File dashboardFile = new File(folderPath + "/failure-dashboard.html");

            try (FileWriter writer = new FileWriter(dashboardFile)) {
                writer.write(html);
            }

            System.out.println("failure-dashboard.html generated: "
                    + dashboardFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}