# Performance tests (JMeter)

This folder contains the Apache JMeter test plan for the StudyMatch REST API, the script that runs it, and the results.

| File | Content |
|---|---|
| `studymatch.jmx` | The JMeter test plan |
| `run-tests.ps1` | Runs the baseline and the load test and writes `results/summary.md` |
| `results/` | Statistics of each run (`baseline-statistics.json`, `load-statistics.json`) and `summary.md` |
| `performance-report.md` | Comparison of the runs and the bottlenecks found |

## What the test plan does

Every virtual user logs in once as the administrator and then repeats this sequence:

1. **Student listing:** `GET /api/students`
2. **Competency retrieval:** `GET /api/students/{id}/competencies` for a random student (1 to 23)
3. **Group generation:** `POST /api/formations` (all 23 students) and then `POST /api/formations/{id}/generate`

Each request checks the HTTP status code (200 or 201). Between two requests there is a think time of 500 ms.

The token is read from the login response and sent as `Authorization: Bearer ...`. The administrator email and password are **not** stored in the test plan: they are passed when the test starts.

## Test data

The tests use the fictional demo dataset that the backend creates on a new database (23 students with ids 1 to 23). Each loop creates one new formation, so the database grows during the tests. Reset the demo data afterwards (see the main README).

## How to reproduce

1. Install **Apache JMeter 5.6 or newer** (download the zip from https://jmeter.apache.org/download_jmeter.cgi and extract it). Java 21 is already required by the project.
2. Start MySQL, create an empty database and start the backend with the administrator variables (see the main README). Wait until the demo students are created.
3. Open a **second** PowerShell terminal in the repository folder and set the variables (use your own values, do not write them in any file):

```powershell
$env:JMETER_HOME = "C:\path\to\apache-jmeter-5.6.3"
$env:ADMIN_EMAIL = "the same ADMIN_EMAIL as the backend"
$env:ADMIN_PASSWORD = "the same ADMIN_PASSWORD as the backend"
```

4. Run both tests:

```powershell
cd docs\performance
.\run-tests.ps1
```

The default load is 20 virtual users with 10 loops each and a ramp-up of 10 seconds. It can be changed:

```powershell
.\run-tests.ps1 -LoadUsers 50 -LoadLoops 10 -RampUp 20
```

5. Open `results\summary.md`. The full JMeter HTML reports are written to `output\` (ignored by git); open `output\load\report\index.html` in a browser for graphs.

To edit the test plan, open `studymatch.jmx` in the JMeter GUI. Do not run the load test from the GUI, because the GUI slows the measurement.

## Measured values

For every request and for all requests together (`Total`) the summary shows the number of samples, the average and median response time, the 95th percentile (p95), the throughput in requests per second and the error rate.

## Notes

- Backend, database and JMeter run on the same computer, so the results depend on that computer and are only meant to compare the baseline with the load test.
- Do not commit `output\`, `jmeter.log` or any file that contains passwords or tokens.
