<?php
require 'insidewood-import-db.php';  // defines mysqli connection

$sql = "SELECT i.*, COUNT(f.importId) AS featureCount"
     . " FROM insidewood_import i"
     . " LEFT JOIN insidewood_import_feature f ON i.importId = f.importId"
     . " GROUP BY i.importId"
     . " ORDER BY i.taxon"
     ;

$result = $mysqli->query($sql);
?>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <title>InsideWood Import List</title>
        <link rel="stylesheet" href="style.css" />
    </head>
<body>
    <h1>InsideWood Import Records</h1>
    <table>
        <thead>
            <tr>
                <th>ImportId</th>
                <th>Taxon</th>
                <th>Type</th>
                <th>Feature Count</th>
                <th>InsideWood URL</th>
                <th>ImportDate</th>
                <th>Processed?</th>
            </tr>
        </thead>
        <tbody>
        <?php
        while ($row = $result->fetch_assoc()) {
            $id = (int)$row['importId'];
            $taxon = htmlspecialchars($row['taxon']);
            $type = $row['woodType'];
            $featureCount = (int)$row['featureCount'];
            $insideWoodUrl = htmlspecialchars($row['insidewoodUrl']);
            $importDate = $row['importDate'];
            $processed = $row['processed'];
        ?>
            <tr>
                <td><a href="insidewood-detail.php?id=<?=$id?>" target="_blank"><?=$id?></a></td>
                <td><span class="binomial"><?=$taxon?></span></a></td>
                <td><?=$type?></td>
                <td><?=$featureCount?></td>
                <td><a href="<?=$insideWoodUrl?>"><?=$insideWoodUrl?></a></td>
                <td><?=$importDate?></td>
                <td><?=$processed?></td>
            </tr>
        <?php } // end while
        ?>
        </tbody>
    </table>
    <?php include 'jquery-sort-th.js'?>
    </body>
</html>
<?php $mysqli->close(); ?>