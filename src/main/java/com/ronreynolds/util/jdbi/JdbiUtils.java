package com.ronreynolds.util.jdbi;

import lombok.extern.slf4j.Slf4j;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.statement.PreparedBatch;

import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;

@Slf4j
public class JdbiUtils {
    public static long nonZeroCount(int[] intArray) {
        return IntStream.of(intArray).filter(v -> v != 0).count();
    }

    /**
     * utility method for consistent handling of batches
     * USAGE:
     * <code>
     * jdbi.useHandle(handle -> JdbiUtils.batchThis(
     * handle, woodYamlImport::prepareBatchInsert, woodDataList, woodYamlImport::bindToBatch, null, maxBatchSize));
     * </code>
     *
     * @param handle          - the Jdbi object
     * @param batchFactory    - creates the PreparedBatch given the connection
     * @param records         - the records to be bound to the batch
     * @param binder          - binds each record's fields to the PreparedBatch
     * @param resultsConsumer - optional callback to receive the results of PreparedBatch.execute
     * @param maxBatchSize    - the max size for a batch
     * @param <DataT>         - the type of the records passed in (and around)
     */
    public static <DataT> void batchThis(Handle handle,
                                         Function<Handle, PreparedBatch> batchFactory,
                                         Collection<DataT> records,
                                         BiConsumer<PreparedBatch, DataT> binder,
                                         Consumer<int[]> resultsConsumer,
                                         int maxBatchSize) {
        log.info("starting transaction");
        handle.begin(); // start a transaction for this batch
        try {
            PreparedBatch batch     = batchFactory.apply(handle);
            int           batchSize = 0;
            for (DataT record : records) {
                binder.accept(batch, record);
                if (++batchSize == maxBatchSize) {
                    log.info("executing batch");
                    int[] result = batch.execute();
                    if (resultsConsumer != null) {
                        resultsConsumer.accept(result);
                    }
                    batchSize = 0;  // reset the batch size
                }
            }
            // if there are any left-overs execute them
            if (batchSize > 0) {
                log.info("inserting final batch of {}", batchSize);
                int[] result = batch.execute();
                if (resultsConsumer != null) {
                    resultsConsumer.accept(result);
                }
            }
            log.info("committing transaction");
            handle.commit();
        } catch (Exception fail) {
            log.error("rolling back transaction due to {}", fail, fail);
            handle.rollback();
            throw fail;
        }
    }
}
