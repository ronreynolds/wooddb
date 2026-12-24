<?php
require 'etl-state-db.php';  // defines mysqli connection

$allRuns    = $mysqli->query("select * from etl_run");
$allJobs    = $mysqli->query("select * from etl_job");
$allQueued  = $mysqli->query("select * from etl_queue");
?>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <title>ETL State View</title>
        <link rel="stylesheet" href="style.css" />
    </head>
<body>
    <h1>ETL Runs</h1>
    <table>
        <thead>
            <tr>
                <th>Run ID</th><th>Run Name</th><th>Source DB</th><th>Started@</th><th>Finished@</th><th>Status</th><th>Message</th>
            </tr>
        </thead>
        <tbody>
        <?php while ($row = $allRuns->fetch_assoc()) {
            $id = (int)$row['run_id'];
        ?>
            <tr>
                <td><a href="etl-run-detail.php?runId=<?=$id?>" target="_blank"><?=$id?></a></td>
                <td><?=$row['run_name']?></td>
                <td><?=$row['source_db']?></td>
                <td><?=$row['started_at']?></td>
                <td><?=$row['finished_at']?></td>
                <td><?=$row['status']?></td>
                <td><?=htmlspecialchars($row['status_message'])?></td>
            </tr>
        <?php } // end while runs
        ?>
        </tbody>
    </table>

    <h1>ETL Jobs</h1>
    <table>
        <thead>
            <tr>
                <th>Job ID</th><th>Run ID</th><th>Source DB</th><th>Source Table</th><th>Source PK</th><th>Status</th><th>Message</th>
            </tr>
        </thead>
        <tbody>
        <?php while ($row = $allJobs->fetch_assoc()) {
        ?>
            <tr>
                <td><?=(int)$row['job_id']?></a></td>
                <td><?=$row['run_id']?></td>
                <td><?=$row['source_db']?></td>
                <td><?=$row['source_table']?></td>
                <td><?=(int)$row['source_record_id']?></td>
                <td><?=$row['status']?></td>
                <td><?=htmlspecialchars($row['status_message'])?></td>
            </tr>
        <?php } // end while jobs
        ?>
        </tbody>
    </table>

    <h1>ETL Queue</h1>
    <table>
        <thead>
            <tr>
                <th>Queue ID</th><th>Source DB</th><th>Source Table</th><th>Source PK</th><th>Created@</th>
            </tr>
        </thead>
        <tbody>
        <?php while ($row = $allQueued->fetch_assoc()) {
        ?>
            <tr>
                <td><?=(int)$row['queue_id']?></td>
                <td><?=$row['source_db']?></td>
                <td><?=$row['source_table']?></td>
                <td><?=(int)$row['source_record_id']?></td>
                <td><?=$row['created_at']?></td>
            </tr>
        <?php } // end while queues
        ?>
        </tbody>
    </table>
    </body>
</html>
<?php $mysqli->close(); ?>


