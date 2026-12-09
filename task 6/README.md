# Task 6 — Working with files in Java

Java 17 project covering serialization, disk analysis, file-copy strategies,
DBUnit, PostgreSQL file sharing and stored procedures, plus a small
annotation-based ORM. File, stream, JDBC, and row-set resources are closed with
try-with-resources where supported.

## Build and tests

```powershell
mvn clean verify
```

The default test run uses temporary files and an in-memory H2 database. The five
DBUnit tests seed their inventory table from
`src/test/resources/inventory-dataset.xml`. PostgreSQL integration tests are
disabled unless explicitly enabled because they require a configured PostgreSQL
server and the SQL resources below.

## Task 1 — Serialization

The serializable model under `serialization.model` mirrors the `User`,
`BankCard`, `CreditBankCard`, `DebitBankCard`, and `Subscription` hierarchy from
Task 1 without modifying that homework. Static card counters and
`serialVersionUID` values are not serialized object state; the model has no
numeric instance fields. `SerializationTest` writes and restores several
different hierarchy instances.

## Task 2 — DiskAnalyzer

The utility scans a directory tree without reading file contents and writes one
selected report to an output file. Function numbers:

1. Path to the file whose name contains the most `s` characters.
2. Up to five largest regular files, in bytes.
3. Average regular-file size across the root and all descendants.
4. File and folder counts by the first character (A–Z, plus `#` for other
   names).

Invalid paths and function numbers are reported to stderr with a non-zero exit
code. Unreadable descendants are listed as warnings while accessible entries
are still analyzed.

```powershell
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.disk.DiskAnalyzer" "-Dexec.args=C:\ 2 disk-analysis.txt"
```

On Windows, use an explicit drive-root path such as `C:\`; the short form `C:`
is normalized to that drive root.

## Task 3 — FastFileMover and measurements

`FastFileMover` supports `file-streams`, `buffered-streams` (100 KiB),
`file-channel`, and `nio2`. The CLI copies to a temporary file, atomically
installs the completed destination when supported, then deletes the source.
The benchmark uses the copy operation so it can reuse the same source.

```powershell
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.filemove.FastFileMover" "-Dexec.args=file-channel C:\input.bin C:\output.bin"
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.filemove.FastFileMoverBenchmark" "-Dexec.args=benchmark-results/fast-file-mover-results.csv 1000"
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.filemove.FastFileMoverBenchmark" "-Dexec.args=benchmark-results/smoke.csv 10 1"
```

The benchmark creates 1 KiB, 100 KiB, 10 MiB, and 1 GiB reference files,
fills them with deterministic non-zero data, measures every strategy, and
writes average elapsed milliseconds per copy to CSV. The default is 1,000
repetitions for every size. An optional third argument changes the 1 GiB
iteration count, for example
`fast-file-mover-results.csv 10 1` for a smaller measurement. A full run
represents several terabytes of writes for the 1 GiB case; run it only when the
available disk capacity and runtime are acceptable. Do not compare results
from different machines or storage devices as if they were universal.

An indicative smoke run on JDK 25.0.4.1 on Windows measured 10 copies for files
up to 10 MiB and one copy for 1 GiB. Times below are average milliseconds per
copy; a single 1 GiB sample is especially noisy.

| File size | FileStreams | Buffered 100 KiB | FileChannel | NIO.2 |
|---|---:|---:|---:|---:|
| 1 KiB | 6.645 | 4.209 | 4.028 | 6.047 |
| 100 KiB | 3.991 | 3.726 | 5.455 | 8.536 |
| 10 MiB | 38.946 | 17.571 | 12.355 | 10.775 |
| 1 GiB | 2,316.823* | 898.028* | 1,603.091* | 1,370.242* |

The small-file results are dominated by temporary-file creation and replacement.
At 10 MiB, NIO.2 and FileChannel were faster than the stream approaches in this
run; at 1 GiB, buffered streams were fastest. The 1 GiB measurements (*) used
only one copy each and do not establish a stable ranking. The assignment's
full 1,000-copy run has not been executed; its CSV is still required for a
statistically stronger report.

## Task 4 — DBUnit

`InventoryDbUnitTest` contains five DBUnit-backed tests for fixture loading,
querying, insertion, update, and deletion. H2 keeps the tests self-contained;
the DBUnit dataset is reloaded before each test.

## Tasks 5 and 6 — PostgreSQL procedures and built-ins

`src/main/resources/db/task5-schema.sql` creates the customer, product, order,
and order-item tables. `task5-procedures.sql` defines named procedures for
customer CRUD, product/order changes, and two joined/aggregated reports.
`CustomerProcedureDao` and `ProcedureReportDao` call them using JDBC
`CallableStatement`. `ProcedurePerformanceComparison` compares a prepared
`INSERT` with the stored-procedure equivalent; run it only after loading the
schema and procedure scripts.

`inspect-procedures.sql` lists this project's procedures.
`drop-procedures.sql` drops only procedures with the `app_` and `share_`
prefixes. `PostgresProcedureLifecycleTest` tests dropping and recreating a
subset from Java; it is deliberately gated separately because it removes the
project's procedures from the configured database. PostgreSQL's built-in
database-size routines are demonstrated by `PostgresDiagnostics`.

The comparison harness reports actual average elapsed times for prepared
inserts and the equivalent `CallableStatement` procedure calls. It has not been
run against PostgreSQL in this environment because no PostgreSQL server is
available. Stored procedures can centralize data rules and reduce network
round-trips when a procedure batches several operations; they also couple the
application to a database dialect and add deployment, versioning, and debugging
work. This single-insert benchmark measures the configured database only and
should not be generalized to other schemas or workloads.

## Task 7 — File sharing

The file-share schema stores file metadata and a PostgreSQL large-object OID.
Binary data is streamed in 64 KiB chunks, so the DAO does not need to hold a
200 MB file in one Java byte array. Save/retrieve metadata and expiry cleanup
use stored procedures through `CallableStatement`; expired items are not
retrievable. Using PostgreSQL large objects avoids assembling a large `bytea`
in application memory, but it requires a transaction during streaming and
careful cleanup of the OID when metadata expires. Stored procedures centralize
the metadata rules but are PostgreSQL-specific. `FileShareDemo` provides a
console interface:

```powershell
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.fileshare.FileShareDemo" "-Dexec.args=save C:\path\to\file.bin 30"
mvn exec:java "-Dexec.mainClass=com.epam.jmp.task6.fileshare.FileShareDemo" "-Dexec.args=get <file-uuid> C:\path\to\restored.bin"
```

Schema relationships:

```mermaid
erDiagram
    SHARED_FILES {
        UUID file_id PK
        VARCHAR file_name
        BIGINT file_size
        OID content_oid
        TIMESTAMPTZ created_at
        TIMESTAMPTZ expires_at
    }
    CUSTOMERS {
        BIGINT customer_id PK
        VARCHAR email
        VARCHAR full_name
    }
    ORDERS {
        BIGINT order_id PK
        BIGINT customer_id FK
        VARCHAR status
    }
    ORDER_ITEMS {
        BIGINT order_item_id PK
        BIGINT order_id FK
        BIGINT product_id FK
        INTEGER quantity
    }
    PRODUCTS {
        BIGINT product_id PK
        VARCHAR sku
        NUMERIC unit_price
    }
    CUSTOMERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : includes
```

The file-sharing table is independent of the order tables; the ER links above
also show the reporting schema used by Tasks 5 and 6.

## Task 8 — JabaORM

`JabaOrm` uses `@Table`, `@Column`, and `@Id` metadata to generate SQL for
single-table save, load, update, and delete operations. Each operation uses a
`CachedRowSet`; identifiers are restricted to safe SQL identifier characters.
The focused tests exercise the complete CRUD path against H2. The current
implementation supports one annotated table and one key field; inheritance
mapping is not included.

## PostgreSQL setup

Create a dedicated database/login (set a local password rather than committing
one), then apply the scripts in order:

```powershell
psql -U postgres -c "CREATE ROLE task6 LOGIN PASSWORD '<local-password>'"
createdb -U postgres -O task6 task6
psql -U postgres -d task6 -f src/main/resources/db/task5-schema.sql
psql -U postgres -d task6 -f src/main/resources/db/task5-procedures.sql
psql -U postgres -d task6 -f src/main/resources/db/fileshare-schema.sql
$env:TASK6_DB_PASSWORD = "<local-password>"
```

The connection defaults are in `src/main/resources/db.properties`. Override
them with `TASK6_DB_URL`, `TASK6_DB_USER`, and `TASK6_DB_PASSWORD`; do not commit
real credentials. The default URL expects a local `task6` database and user.
To run PostgreSQL integration tests after loading the scripts:

```powershell
mvn verify "-Dtask6.postgres.integration=true"
```

The procedure lifecycle test is intentionally separate and destructive to the
project's routines; run it only against a disposable Task 6 database:

```powershell
mvn test "-Dtask6.postgres.lifecycle.test=true"
```
