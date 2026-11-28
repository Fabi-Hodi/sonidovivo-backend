-- Consultas para mostrar en la presentación que los datos persisten en PostgreSQL.
-- Entrar desde la EC2:  psql -h ENDPOINT_DEL_RDS -U postgres -d sonido_vivo      (dentro de psql: \dt lista las tablas, \q sale)

-- Usuarios con su rol (la contraseña está guardada como hash BCrypt $2a$12$...)
SELECT u.id, u.nombre, u.correo, r.nombre AS rol, u.activo, LEFT(u.password_hash, 20) AS hash_inicio
FROM usuario u JOIN rol r ON r.id = u.rol_id
ORDER BY u.id;

-- Productos por categoría
SELECT c.nombre AS categoria, COUNT(*) AS productos, SUM(p.stock) AS unidades
FROM producto p JOIN categoria c ON c.id = p.categoria_id
WHERE p.activo
GROUP BY c.nombre
ORDER BY c.nombre;

-- Productos por marca
SELECT m.nombre AS marca, COUNT(*) AS productos
FROM producto p JOIN marca m ON m.id = p.marca_id
GROUP BY m.nombre
ORDER BY productos DESC;

-- Pedidos con su entrega, pago y detalle
SELECT pe.id, u.correo, te.codigo AS entrega, pe.estado, pe.total,
       pa.estado AS pago, '**** ' || pa.ultimos_digitos AS tarjeta,
       pr.codigo, d.cantidad, d.precio_unitario
FROM pedido pe
JOIN usuario u          ON u.id = pe.usuario_id
JOIN tipo_entrega te    ON te.id = pe.tipo_entrega_id
LEFT JOIN pago pa       ON pa.pedido_id = pe.id
JOIN detalle_pedido d   ON d.pedido_id = pe.id
JOIN producto pr        ON pr.id = d.producto_id
ORDER BY pe.id DESC;
