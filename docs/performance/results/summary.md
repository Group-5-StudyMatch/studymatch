# Performance test results

Date: 2026-12-06 12:51

## Environment

- OS: Microsoft Windows 11 Home
- CPU: AMD Ryzen AI 7 350 w/ Radeon 860M              
- RAM: 15.2 GB
- Java: openjdk version "21.0.12.1" 2026-08-18 LTS
- JMeter: apache-jmeter-5.6.3
- Backend, MySQL and JMeter ran on the same computer (local environment, demo dataset of 23 fictional students)

## Load configuration

| Run | Virtual users | Loops per user | Ramp-up (s) | Think time between requests |
|---|---|---|---|---|
| Baseline | 1 | 20 | 1 | 500 ms |
| Load | 20 | 10 | 10 | 500 ms |

Times are in milliseconds. p95 = 95th percentile.

## Results

| Request | Run | Samples | Average | Median | p95 | Throughput (req/s) | Error rate |
|---|---|---|---|---|---|---|---|
| Competency retrieval | Baseline | 20 | 46 | 42 | 128 | 0.42 | 0.0% |
| Competency retrieval | Load | 200 | 24 | 21 | 47 | 6.54 | 0.0% |
| Create formation | Baseline | 20 | 97 | 76 | 253 | 0.42 | 0.0% |
| Create formation | Load | 200 | 51 | 45 | 86 | 6.53 | 0.0% |
| Generate groups | Baseline | 20 | 330 | 285 | 576 | 0.41 | 0.0% |
| Generate groups | Load | 200 | 244 | 228 | 321 | 6.50 | 0.0% |
| Login | Baseline | 1 | 130 | 130 | 130 | 7.69 | 0.0% |
| Login | Load | 20 | 123 | 96 | 234 | 2.13 | 0.0% |
| Student listing | Baseline | 20 | 24 | 18 | 112 | 0.41 | 0.0% |
| Student listing | Load | 200 | 9 | 8 | 18 | 6.54 | 0.0% |
| Total | Baseline | 81 | 124 | 56 | 455 | 1.59 | 0.0% |
| Total | Load | 820 | 83 | 38 | 268 | 24.64 | 0.0% |
