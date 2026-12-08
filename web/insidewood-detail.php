<?php
require 'insidewood-import-db.php';  // defines mysqli connection

$id = (int)($_GET['id'] ?? 0);
if ($id <= 0) {
    http_response_code(400);
    exit('Invalid id');
}

const importSql = "select * from insidewood_import where importId = ?";
const featureSql = "select iif.status, f.woodType, f.featureNumber, f.featureDescription from"
             ." insidewood_import_feature iif join iawa_feature f on iif.featureId = f.featureId"
             ." where iif.importId = ?"
             ." order by f.featureNumber";

$stmt = $mysqli->prepare(importSql);
$stmt->bind_param("i", $id);
$stmt->execute();
$result = $stmt->get_result();

if ($row = $result->fetch_assoc()) {
    $importId = $row['importId'];
    $importDate = $row['importDate'];
    $processed = $row['processed'];
    $taxon = htmlspecialchars($row['taxon']);
    $insideWoodUrl = $row['insidewoodUrl'];
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title><?=$taxon?></title>
    <link rel="stylesheet" href="style.css" />
</head>
<body>
    <h1><span class="binomial"><?=$taxon?></span></h1>
    <table class="fields">
        <tr><td>Wood Type</td>      <td><?=$row['woodType']?></td></tr>
        <tr><td>InsideWood URL</td> <td><a href="<?=$insideWoodUrl?>"><?=$insideWoodUrl?></a></td>
        <tr><td>Features</td>
            <td><table>
                <tr><th>Wood Type</th><th>Feature #</th><th>Status</th><th>Feature Description</th></tr>
                <?php
                $stmt = $mysqli->prepare(featureSql);
                $stmt->bind_param("i", $id);
                $stmt->execute();
                $result = $stmt->get_result();
                while ($feature = $result->fetch_assoc()) {
                ?>
                <tr>
                    <td><?=$feature['woodType']?></td>
                    <td><?=$feature['featureNumber']?></td>
                    <td><?=$feature['status']?></td>
                    <td><?=$feature['featureDescription']?></td></tr>
                <?php } // while row
                ?>
            </table></td>
        </tr>
    </table>
    <p class="meta">
        <ul>
            <li>Imported : <?=htmlspecialchars(date('Y-M-j H:i', strtotime($importDate)))?></li>
            <li>ID       : <?=$importId?></li>
            <li>Processed: <?=$processed ? 'Yes' : 'No'?></li>
        </ul>
    </p>
</body>
</html>
<?php
} else { // no row found
    http_response_code(404);
    exit('Record not found');
}
$mysqli->close();
?>