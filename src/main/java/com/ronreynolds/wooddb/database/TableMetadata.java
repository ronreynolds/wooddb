package com.ronreynolds.wooddb.database;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.statement.PreparedBatch;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public record TableMetadata<Model>(String tableName, List<String> insertColumnNames, BiConsumer<PreparedBatch, Model> bindFunction) {
    /**
     * generate the insert-into batch query for this type
     * @param handle JDBI connection handle
     * @return the batch created/modified to insert a record of the Model type
     */
    public PreparedBatch prepareBatchInsert(Handle handle) {
        return handle.prepareBatch(
                "insert into " + tableName + " (" + String.join(",", insertColumnNames) + ")" +
                        "values (" + insertColumnNames.stream().map(name -> ":" + name).collect(Collectors.joining(",")) + ")"
        );
    }
    /**
     * generate the replace-into batch query for this type
     * @param handle JDBI connection handle
     * @return the batch created/modified to overwrite a record of the Model type
     */
    public PreparedBatch prepareBatchReplace(Handle handle) {
        return handle.prepareBatch(
                "replace into " + tableName + " (" + String.join(",", insertColumnNames) + ")" +
                        "values (" + insertColumnNames.stream().map(name -> ":" + name).collect(Collectors.joining(",")) + ")"
        );
    }

    public void bindToBatch(PreparedBatch batch, Model type) {
        bindFunction.accept(batch, type);
    }
}
