package failureintelligence;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class MasterDashboardHtmlGenerator {

    public static void generateMasterDashboardHtml() {

        try {
            String baseFolderPath =
                    System.getProperty("user.dir") + "/failure-history";

            File dataFile =
                    new File(baseFolderPath + "/master-dashboard-data.json");

            String masterData =
                    Files.readString(dataFile.toPath());

            String html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Master Failure Intelligence Dashboard</title>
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
                             
                             .charts {
                                 display: grid;
                                 grid-template-columns: 1fr 1fr;
                                 gap: 24px;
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
                        </style>
                    </head>

                    <body>

                        <h1>Master Failure Intelligence Dashboard</h1>

                        <div class="metrics">
                            <div class="metric">
                                <h3>Total Runs</h3>
                                <div class="metric-value" id="totalRuns">0</div>
                            </div>

                            <div class="metric">
                                <h3>Total Failures</h3>
                                <div class="metric-value" id="totalFailures">0</div>
                            </div>

                            <div class="metric">
                                <h3>Unique Exception Types</h3>
                                <div class="metric-value" id="uniqueExceptionTypes">0</div>
                            </div>
                        </div>

                        <div class="card" style="margin-bottom:20px;">
                            <h3>Historical Failure Trend</h3>
                            <canvas id="trendChart"></canvas>
                        </div>

                        <div class="charts">
                            <div class="card">
                                <h3>Overall Exceptions Across Runs</h3>
                                <canvas id="exceptionChart"></canvas>
                            </div>

                            <div class="card">
                                <h3>Overall Categories Across Runs</h3>
                                <canvas id="categoryChart"></canvas>
                            </div>
                        </div>

                        <div class="card">
                            <h3>Repeated Failing Tests</h3>
                            <table>
                                <thead>
                                    <tr>
                                        <th>Test Name</th>
                                        <th>Failure Count</th>
                                    </tr>
                                </thead>
                                <tbody id="repeatedTestsTable"></tbody>
                            </table>
                        </div>

                        <script>
                            const data = __MASTER_DASHBOARD_DATA__;

                            document.getElementById('totalRuns').innerText =
                                data.totalRuns || 0;

                            document.getElementById('totalFailures').innerText =
                                data.totalFailures || 0;

                            document.getElementById('uniqueExceptionTypes').innerText =
                                data.uniqueExceptionTypes || 0;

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
                                               text: 'Execution Date (ddMMyy)',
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

                            new Chart(document.getElementById('exceptionChart'), {
                                type: 'bar',
                                data: {
                                    labels: Object.keys(data.overallExceptionCount || {}),
                                    datasets: [{
                                        label: 'Exception Count',
                                        data: Object.values(data.overallExceptionCount || {}),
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
                                    }
                                }
                            });

                            new Chart(document.getElementById('categoryChart'), {
                                type: 'pie',
                                data: {
                                    labels: Object.keys(data.overallCategoryCount || {}),
                                    datasets: [{
                                        label: 'Category Count',
                                        data: Object.values(data.overallCategoryCount || {}),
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

                            const repeatedTable =
                                document.getElementById('repeatedTestsTable');

                            const repeatedTests = data.repeatedTests || [];

                            if (repeatedTests.length === 0) {
                                repeatedTable.innerHTML =
                                    '<tr><td colspan="2">No repeated failures found</td></tr>';
                            } else {
                                repeatedTests.forEach(test => {
                                    const row = document.createElement('tr');

                                    row.innerHTML = `
                                        <td>${test.testName || ''}</td>
                                        <td><span class="badge">${test.failureCount || 0}</span></td>
                                    `;

                                    repeatedTable.appendChild(row);
                                });
                            }
                        </script>
                    </body>
                    </html>
                    """;

            html = html.replace(
                    "__MASTER_DASHBOARD_DATA__",
                    masterData
            );

            File outputFile =
                    new File(baseFolderPath + "/master-dashboard.html");

            try (FileWriter writer = new FileWriter(outputFile)) {
                writer.write(html);
            }

            System.out.println("master-dashboard.html generated: "
                    + outputFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}