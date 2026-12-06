# Performance report

Date: 2026-12-06. Test plan: `studymatch.jmx` (how to run it: `README.md`). Raw results: `results/`.

## Environment

Backend (Java 21), MySQL and JMeter 5.6.3 ran on the same laptop (15.2 GB RAM, details in `results/summary.md`). Data: the demo dataset with 23 fictional students. Every virtual user logs in once as admin and uses the token for the other requests.

## Load configuration

| Run | Users | Loops per user | Ramp-up | Think time |
|---|---|---|---|---|
| Baseline | 1 | 20 | 1 s | 500 ms |
| Load | 20 | 10 | 10 s | 500 ms |

One loop: student listing, competencies of a random student, create a formation with all 23 students, generate its groups.

## Results

Times in ms, p95 = 95th percentile.

| Request | Run | Average | Median | p95 | Errors |
|---|---|---|---|---|---|
| Student listing | Baseline | 24 | 18 | 112 | 0% |
| Student listing | Load | 9 | 8 | 18 | 0% |
| Competency retrieval | Baseline | 46 | 42 | 128 | 0% |
| Competency retrieval | Load | 24 | 21 | 47 | 0% |
| Create formation | Baseline | 97 | 76 | 253 | 0% |
| Create formation | Load | 51 | 45 | 86 | 0% |
| Generate groups | Baseline | 330 | 285 | 576 | 0% |
| Generate groups | Load | 244 | 228 | 321 | 0% |
| Login | Baseline | 130 | 130 | 130 | 0% |
| Login | Load | 123 | 96 | 234 | 0% |
| Total | Baseline | 124 | 56 | 455 | 0% |
| Total | Load | 83 | 38 | 268 | 0% |

Throughput: 1.59 requests/s in the baseline, 24.64 requests/s under load.

## Baseline vs load

With 20 users the throughput grew about 15 times and there were no errors, so 20 users do not reach the limit of the API. The load times are not higher than the baseline, they are even lower. The baseline ran first on a backend that had just started, so it includes the warm-up of the JVM. That means the two runs cannot be compared exactly.

## Bottlenecks

- Generating groups is the slowest request (244 ms on average under load). It is 25% of the requests but about 72% of the total response time.
- A likely reason, from reading the code (not measured): the generation calculates the competencies of every selected student one by one, and each calculation reads the academic records, course unit skills and self-assessment from the database. For 23 students this makes many small queries. One competency request alone takes 24 ms.
- Creating a formation takes 51 ms because every selected student is saved. This is fine.
- Login takes about 120 ms because of the BCrypt password hashing. This is expected and it only happens once per user.
- The student listing is fast (9 ms), but it was only tested with 23 students.

## Ideas to improve

- Load the data of all selected students with one query each instead of several queries per student.
- Reuse the competency vectors during one generation.
- Test again with more students and more users to find the real limit.

## Limitations

Backend, database and JMeter shared one computer, only 20 users and 23 students were used, and the baseline had no warm-up.