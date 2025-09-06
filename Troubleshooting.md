# Batch Processing Demo — Troubleshooting & Fixes

This README lists the issues encountered while building the Spring Batch demo, explains the root cause for each, and gives the concrete fixes applied.

---

## Summary of main issues encountered

1. **Could not connect / Unknown database**
    - Symptom: `MySQL Error 1049: Unknown database 'batch-processing-demo'` or similar when connecting with MySQLShell.
    - Cause: Wrong database name or not created.
    - Fix: Create the DB (or update `spring.datasource.url`) and verify with `SHOW DATABASES;`. Use consistent DB name (`batch_processing_demo` recommended).

2. **JobRepository is mandatory / application failed to create Step/Job**
    - Symptom: `java.lang.IllegalStateException: JobRepository is mandatory` while creating steps/jobs.
    - Cause: Usually caused by misconfigured Spring Batch infrastructure or providing a custom `JobRepository` bean that isn't wired correctly. Spring Boot auto-configures a JobRepository when you include `spring-boot-starter-batch`.
    - Fix:
        - Remove unnecessary custom `BatchRepositoryConfig` unless you need custom settings.
        - Or, if you need it, ensure it gets `DataSource` and `PlatformTransactionManager` beans and sets `databaseType` correctly. In most dev flows you can remove it and let Spring Boot auto-configure.

3. **Bad SQL grammar / Unknown columns (schema mismatch)**
    - Symptom: `Unknown column 'SE.CREATE_TIME' in 'field list'` or SQL syntax errors for BATCH_* tables.
    - Cause: Spring Batch expects certain columns (and column names) in the Batch metadata tables. If tables were created by an older/newer schema, columns may differ.
    - Fix:
        - Use the correct schema for your Spring Batch version (Spring Batch ships SQL for each platform).
        - Either set `spring.batch.jdbc.initialize-schema=always` (let Spring create the batch tables automatically), or provide a `schema.sql` that contains the expected table structure for your Spring Batch version.
        - If you maintain your own SQL file, ensure it contains all required columns (CREATE_TIME, LAST_UPDATED, VERSION, etc.) expected by Spring Batch.

4. **`PreparedStatementCallback; bad SQL grammar [INSERT INTO BATCH_JOB_EXECUTION_PARAMS ...]` and `Could not increment ID for BATCH_JOB_SEQ`**
    - Symptom: Failure when Spring Batch tries to increment sequence tables or insert parameters.
    - Cause: Sequence helper tables (BATCH_JOB_SEQ, BATCH_JOB_EXECUTION_SEQ, etc.) may be missing or incorrectly defined (wrong column names or types).
    - Fix:
        - Create the sequence tables (in MySQL they are usually simple single-column tables used to simulate sequences) with the proper column and data type (BIGINT / BIGINT UNSIGNED).
        - Make sure all BATCH tables and sequence tables are created with the exact names and columns that Spring Batch expects.

5. **CSV parsing errors / bean property not writable**
    - Symptom: `Parsing error at line: 2 ... Invalid property 'firstName' of bean class Customer: Bean property 'firstName' is not writable` or `FlatFileParseException`.
    - Cause:
        - Wrong or missing getters/setters on the entity (BeanWrapperFieldSetMapper uses property setters).
        - Wrong CSV path or wrong header names (tokenizer names don't match bean property names).
    - Fix:
        - Add getters/setters (or use Lombok `@Getter`/`@Setter`). Ensure field names in `DelimitedLineTokenizer.setNames(...)` exactly match bean property names.
        - Use `ClassPathResource("customers.csv")` and place the file at `src/main/resources/customers.csv` (not src/main/resource/).

6. **No rows in `customers_info` despite successful reads**
    - Symptom: `READ_COUNT > 0`, `WRITE_COUNT = 0`, `FILTER_COUNT = READ_COUNT`.
    - Cause: The `ItemProcessor` returned `null` for every item (returning `null` means "filter this item" in Spring Batch).
    - Fix:
        - Modify the processor to return the `Customer` instance (or a transformed version) instead of `null`.
        - Example: `public Customer process(Customer c) { return c; }` — then gradually add validation.

7. **Tasklet vs Chunk processing confusion**
    - Symptom: Step only printed logs but did not save data.
    - Cause: Tasklet-based step in example printed `System.out.println` only; chunk-based step is required to use reader/processor/writer pipeline that writes data in chunks.
    - Fix:
        - Use a chunk-oriented step:
          ```
          .<Customer,Customer>chunk(10)
          .reader(reader())
          .processor(processor())
          .writer(writer())
          ```
        - Add listeners if you need debug info.

---

## Concrete changes recommended (applied in project)

1. Put `customers.csv` in `src/main/resources/customers.csv`. Use `ClassPathResource` in reader. Example header:
