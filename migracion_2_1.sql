-- =====================================================================
--  Migracion 2.1 — metadatos comerciales de obra y geometria de sala
--
--  Ejecutar UNA sola vez sobre una base multiteatro_db ya existente.
--  Para una base nueva alcanza con script.sql (que ya incluye las columnas
--  y los datos de ejemplo).
--
--  Las imagenes de las 10 obras semilla se guardan como rutas del frontend
--  (/assets/obras/...) porque esos archivos ya existen y no hay que
--  regenerarlos. Las obras nuevas suben su imagen a /api/obras/imagen y
--  guardan la URL publica devuelta por el backend (/uploads/obras/...).
-- =====================================================================

USE multiteatro_db;

-- ---------------------------------------------------------------------
-- Obra: imagen, afiche, elenco, genero comercial, publicacion y preventa.
-- ---------------------------------------------------------------------
ALTER TABLE obra
  ADD COLUMN imagen_url VARCHAR(500) NULL AFTER duracion_minutos,
  ADD COLUMN afiche_url VARCHAR(500) NULL AFTER imagen_url,
  ADD COLUMN elenco     VARCHAR(255) NULL AFTER afiche_url,
  ADD COLUMN genero     VARCHAR(100) NULL AFTER elenco,
  ADD COLUMN publicada  BOOLEAN NOT NULL DEFAULT TRUE AFTER genero,
  ADD COLUMN preventa   BOOLEAN NOT NULL DEFAULT TRUE AFTER publicada,
  ADD COLUMN layout     VARCHAR(100) NULL AFTER preventa;

-- ---------------------------------------------------------------------
-- Sala: layout y geometria como dato persistido (no derivado de butacas).
-- ---------------------------------------------------------------------
ALTER TABLE sala
  ADD COLUMN layout    VARCHAR(100) NOT NULL DEFAULT 'Platea central' AFTER capacidad,
  ADD COLUMN filas     INT NOT NULL DEFAULT 5 AFTER layout,
  ADD COLUMN columnas  INT NOT NULL DEFAULT 5 AFTER filas,
  ADD COLUMN vip_filas INT NOT NULL DEFAULT 1 AFTER columnas;

-- ---------------------------------------------------------------------
-- Metadatos de las obras que ya existian en la base.
-- ---------------------------------------------------------------------
UPDATE obra
SET
  imagen_url = CASE id
    WHEN 1  THEN '/assets/obras/toc-toc.jpg'
    WHEN 2  THEN '/assets/obras/LA-FUNCION-QUE-SALE-MAL.jpg'
    WHEN 3  THEN '/assets/obras/la-odisea-de-florencio-varela.jpg'
    WHEN 4  THEN '/assets/obras/barrio-privado.webp'
    WHEN 5  THEN '/assets/obras/pablo-picotto.webp'
    WHEN 6  THEN '/assets/obras/julian-bellese.webp'
    WHEN 7  THEN '/assets/obras/turco-naim.webp'
    WHEN 8  THEN '/assets/obras/Jammin-1.jpeg'
    WHEN 9  THEN '/assets/obras/nino-salvaje-1.jpeg'
    WHEN 10 THEN '/assets/obras/beatles-2.jpeg'
    ELSE imagen_url
  END,
  afiche_url = CASE id
    WHEN 1  THEN '/assets/obras/toc-toc.jpg'
    WHEN 2  THEN '/assets/obras/LA-FUNCION-QUE-SALE-MAL.jpg'
    WHEN 3  THEN '/assets/obras/la-odisea-de-florencio-varela.jpg'
    WHEN 4  THEN '/assets/obras/barrio-privado.webp'
    WHEN 5  THEN '/assets/obras/pablo-picotto.webp'
    WHEN 6  THEN '/assets/obras/julian-bellese.webp'
    WHEN 7  THEN '/assets/obras/turco-naim.webp'
    WHEN 8  THEN '/assets/obras/Jammin-2.jpeg'
    WHEN 9  THEN '/assets/obras/nino-salvaje-2.jpeg'
    WHEN 10 THEN '/assets/obras/beatles-1.jpeg'
    ELSE afiche_url
  END,
  elenco = CASE id
    WHEN 1  THEN 'De Laurent Baffie • Comedia'
    WHEN 2  THEN 'De Henry Lewis, Jonathan Sayer y Henry Shields'
    WHEN 3  THEN 'Dir. Mariano Bragan'
    WHEN 4  THEN 'De Alicia Fuentes'
    WHEN 5  THEN 'Stand-up de observación'
    WHEN 6  THEN 'Stand-up comedy'
    WHEN 7  THEN 'Un turco suelto!'
    WHEN 8  THEN 'Banda de pop-rock'
    WHEN 9  THEN 'Rock alternativo • AFTERTINA'
    WHEN 10 THEN 'Tributo a The Beatles'
    ELSE elenco
  END,
  genero = CASE id
    WHEN 1  THEN 'Teatro • Comedia'
    WHEN 2  THEN 'Teatro • Comedia de enredos'
    WHEN 3  THEN 'Teatro • Aventura'
    WHEN 4  THEN 'Teatro • Drama'
    WHEN 5  THEN 'Stand-Up'
    WHEN 6  THEN 'Stand-Up'
    WHEN 7  THEN 'Stand-Up'
    WHEN 8  THEN 'Concierto • Pop Rock'
    WHEN 9  THEN 'Concierto • Rock Alternativo'
    WHEN 10 THEN 'Concierto • Tributo'
    ELSE genero
  END
WHERE id BETWEEN 1 AND 10;

UPDATE obra SET layout = COALESCE(layout, 'Platea central');

-- ---------------------------------------------------------------------
-- Completar filas/columnas/VIP de cada sala a partir de sus butacas reales.
-- ---------------------------------------------------------------------
UPDATE sala s
JOIN (
  SELECT a.sala_id,
         COUNT(DISTINCT a.fila) AS filas,
         MAX(a.numero) AS columnas,
         COUNT(DISTINCT CASE WHEN ta.nombre = 'VIP' THEN a.fila END) AS vip_filas
  FROM asiento a
  JOIN tipo_asiento ta ON ta.id = a.tipo_asiento_id
  GROUP BY a.sala_id
) x ON x.sala_id = s.id
SET s.filas = x.filas,
    s.columnas = x.columnas,
    s.vip_filas = x.vip_filas,
    s.capacidad = x.filas * x.columnas;
