<?php
require 'conexion.php';
if (!isset($_SESSION['id'])) { header('Location: login.php'); exit; }

// Atender un paciente (lo envía el formulario de cada fila, después de confirmar)
if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['atender'])) {
    $codigo = $_POST['atender'];
    $sql = $conexion->prepare("UPDATE pacientes SET estado = 'Atendido' WHERE codigo = ? AND estado <> 'Atendido'");
    $sql->bind_param('s', $codigo);
    $sql->execute();
    if ($sql->affected_rows > 0) { $_SESSION['mensaje'] = 'Paciente ' . $codigo . ' atendido'; }
    header('Location: panel.php');
    exit;
}
$mensaje = $_SESSION['mensaje'] ?? '';
unset($_SESSION['mensaje']);

// Buscar y filtrar
$buscar = trim($_GET['buscar'] ?? '');
$estado = $_GET['estado'] ?? 'Todos';
$patron = '%' . $buscar . '%';
if ($estado === 'Todos' || $estado === '') {
    $sql = $conexion->prepare('SELECT codigo, titulo, atencion, estado FROM pacientes WHERE titulo LIKE ? ORDER BY id');
    $sql->bind_param('s', $patron);
} else {
    $sql = $conexion->prepare('SELECT codigo, titulo, atencion, estado FROM pacientes WHERE titulo LIKE ? AND estado = ? ORDER BY id');
    $sql->bind_param('ss', $patron, $estado);
}
$sql->execute();
$pacientes = $sql->get_result()->fetch_all(MYSQLI_ASSOC);
$n = count($pacientes);
if (isset($_GET['buscar']) || isset($_GET['estado'])) {
    $resultado = $n === 1 ? '1 paciente encontrado' : $n . ' pacientes encontrados';
} else {
    $resultado = $n . ' pacientes en el sistema';
}
$esAdmin = $_SESSION['rol'] === 'Administrador';
if ($esAdmin) {
    $totalUsuarios = $conexion->query('SELECT COUNT(*) FROM usuarios')->fetch_row()[0];
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Panel - VetCan</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header>
    <h1>VetCan · Panel</h1>
    <div class="usuario">
        <span id="bienvenida">Bienvenido(a), <?= e($_SESSION['nombre']) ?></span>
        <span id="rol">Rol: <?= e($_SESSION['rol']) ?></span>
        <a href="salir.php"><button id="btnSalir" class="gris" type="button">Cerrar sesión</button></a>
    </div>
</header>
<main>
    <div class="tarjeta">
        <h2 style="margin-top:0">Resumen</h2>
        <p id="cargando" class="estado">Cargando resumen...</p>
        <p id="resumen" class="estado" style="display:none"></p>
    </div>

    <div class="tarjeta">
        <h2 style="margin-top:0">Pacientes</h2>
        <form class="fila" id="filaBusqueda" method="get">
            <input type="text" id="buscar" name="buscar" placeholder="Buscar por título" value="<?= e($buscar) ?>">
            <select id="filtroEstado" name="estado" style="width:180px">
                <?php foreach (['Todos', 'En espera', 'En consulta', 'Atendido'] as $op): ?>
                    <option <?= $estado === $op ? 'selected' : '' ?>><?= $op ?></option>
                <?php endforeach; ?>
            </select>
            <button id="btnBuscar" type="submit">Buscar</button>
        </form>
        <p id="resultado" class="estado"><?= e($resultado) ?></p>
        <table id="tablaPacientes">
            <thead><tr><th>ID</th><th>Título</th><th>Atencion</th><th>Estado</th><th>Acción</th></tr></thead>
            <tbody>
            <?php foreach ($pacientes as $t): ?>
                <tr id="fila-<?= e($t['codigo']) ?>">
                    <td><?= e($t['codigo']) ?></td>
                    <td><?= e($t['titulo']) ?></td>
                    <td><?= e($t['atencion']) ?></td>
                    <td id="estado-<?= e($t['codigo']) ?>" class="<?= e(str_replace(' ', '-', $t['estado'])) ?>"><?= e($t['estado']) ?></td>
                    <td>
                        <form method="post" style="margin:0" onsubmit="return confirm('¿Atender el paciente <?= e($t['codigo']) ?>?')">
                            <input type="hidden" name="atender" value="<?= e($t['codigo']) ?>">
                            <button id="btnAtender-<?= e($t['codigo']) ?>" class="rojo" type="submit" <?= $t['estado'] === 'Atendido' ? 'disabled' : '' ?>>Atender</button>
                        </form>
                    </td>
                </tr>
            <?php endforeach; ?>
            </tbody>
        </table>
        <?php if ($mensaje): ?><div id="mensaje" class="ok"><?= e($mensaje) ?></div><?php endif; ?>
        <p class="fila" style="margin-top:16px">
            <button id="btnNuevo" class="verde" type="button" onclick="location.href='nuevo.php'">Nuevo paciente</button>
            <button id="btnReporte" type="button">Generar reporte</button>
            <button id="btnOculto" type="button" style="display:none">Oculto</button>
        </p>
        <div id="zonaReporte"></div>
    </div>

    <?php if ($esAdmin): ?>
    <div class="tarjeta" id="seccionAdmin">
        <h2 style="margin-top:0">Administración</h2>
        <p id="totalUsuarios">Usuarios registrados: <?= (int)$totalUsuarios ?></p>
    </div>
    <?php endif; ?>
</main>
<script>
    // El resumen viene de la API y tarda 1.5 s en llegar (para practicar esperas)
    fetch('api/resumen.php')
        .then(function (r) { return r.json(); })
        .then(function (d) {
            document.getElementById('cargando').style.display = 'none';
            var r = document.getElementById('resumen');
            r.textContent = d.texto;
            r.style.display = '';
        })
        .catch(function () { document.getElementById('cargando').textContent = 'No se pudo cargar el resumen'; });

    // El reporte tarda 2 s: el elemento #reporte se CREA recién cuando termina
    document.getElementById('btnReporte').addEventListener('click', function () {
        var boton = this;
        boton.disabled = true;
        boton.textContent = 'Generando...';
        document.getElementById('zonaReporte').innerHTML = '';
        fetch('api/reporte.php')
            .then(function (r) { return r.json(); })
            .then(function (d) {
                var div = document.createElement('div');
                div.id = 'reporte';
                div.className = 'ok';
                div.textContent = d.mensaje;
                document.getElementById('zonaReporte').appendChild(div);
                boton.disabled = false;
                boton.textContent = 'Generar reporte';
            });
    });
</script>
</body>
</html>
