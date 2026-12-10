package com.ronreynolds.wooddb.etl.wooddatabase;

public class ETLMain {
    public static void main(String[] args) {
        /*
        When you move on to breaking those staging rows into reference tables and enums:
• Wrap Each Record in a Transaction.
Use jdbi.useTransaction(handle -> { ... }) per staging row so that if a lookup or foreign-key insert fails halfway through,
that row rolls back cleanly and stays marked processed = FALSE.

• Use INSERT IGNORE or ON DUPLICATE KEY UPDATE for Lookup Tables.
For reference tables, insert the lookup value and fetch its ID in one clean helper method before inserting the main entity row.

         */
    }
}
