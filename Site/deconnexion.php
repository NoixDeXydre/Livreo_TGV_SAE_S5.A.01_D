<?php
require __DIR__ . '/includes/authentification.php';

se_deconnecter();
header('Location: connexion.php');
exit;
