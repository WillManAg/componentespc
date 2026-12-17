/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.20-13.0.2-MariaDB, for osx10.23 (arm64)
--
-- Host: localhost    Database: componentespc
-- ------------------------------------------------------
-- Server version	13.0.2-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

--
-- Dumping data for table `categoria`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` (`id_categoria`, `nombre`) VALUES (5,'Almacenamiento'),
(7,'Cajas'),
(6,'Fuentes de alimentación'),
(4,'Memoria RAM'),
(3,'Placas base'),
(1,'Procesadores'),
(8,'Refrigeración'),
(2,'Tarjetas gráficas');
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Dumping data for table `producto`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
/*!40000 ALTER TABLE `producto` DISABLE KEYS */;
INSERT INTO `producto` (`id_producto`, `nombre`, `descripcion`, `precio`, `stock`, `imagen`, `id_categoria`) VALUES (1,'AMD Ryzen 5 7600','Procesador de 6 núcleos para equipos de sobremesa con socket AM5.',199.90,11,'img/productos/ryzen-5-7600.webp',1),
(2,'Intel Core i5-14400F','Procesador de sobremesa con socket LGA1700, sin gráficos integrados.',179.90,8,'img/productos/i5-14400f.webp',1),
(3,'NVIDIA GeForce RTX 4060 8 GB','Tarjeta gráfica dedicada de 8 GB para juegos y creación de contenido.',299.90,10,'img/productos/rtx-4060.webp',2),
(4,'AMD Radeon RX 7700 XT 12 GB','Tarjeta gráfica dedicada de 12 GB para juegos.',429.90,0,'img/productos/rx-7700-xt.webp',2),
(5,'MSI B650 Tomahawk WiFi','Placa base ATX con socket AM5 y soporte para memoria DDR5.',199.90,6,'img/productos/msi-b650.webp',3),
(6,'ASUS TUF Gaming B760-Plus WiFi','Placa base ATX con socket LGA1700 y conectividad WiFi.',169.90,5,'img/productos/asus-b760.webp',3),
(7,'Corsair Vengeance DDR5 32 GB','Kit de memoria RAM de 32 GB compuesto por dos módulos de 16 GB.',109.90,18,'img/productos/corsair-ddr5-32.webp',4),
(8,'Kingston Fury Beast DDR4 16 GB','Kit de memoria RAM de 16 GB compuesto por dos módulos de 8 GB.',49.90,20,'img/productos/kingston-ddr4-16.webp',4),
(9,'Samsung 990 PRO 1 TB','Unidad SSD NVMe M.2 de 1 TB de capacidad.',109.90,14,'img/productos/samsung-990-pro.webp',5),
(10,'Crucial MX500 1 TB','Unidad SSD SATA de 2,5 pulgadas y 1 TB de capacidad.',69.90,9,'img/productos/crucial-mx500.webp',5),
(11,'Corsair RM750e 750 W','Fuente de alimentación modular de 750 W con certificación 80 PLUS Gold.',109.90,7,'img/productos/corsair-rm750e.webp',6),
(12,'MSI MAG A650BN 650 W','Fuente de alimentación de 650 W con certificación 80 PLUS Bronze.',59.90,11,'img/productos/msi-a650bn.webp',6),
(13,'NZXT H5 Flow','Caja de formato semitorre con panel frontal ventilado.',89.90,4,'img/productos/nzxt-h5-flow.webp',7),
(14,'Corsair 4000D Airflow','Caja ATX de formato semitorre orientada al flujo de aire.',99.90,5,'img/productos/corsair-4000d.webp',7),
(15,'DeepCool AK400','Disipador de aire para procesador con ventilador de 120 mm.',34.90,15,'img/productos/deepcool-ak400.webp',8),
(16,'Arctic Liquid Freezer III 240','Refrigeración líquida para procesador con radiador de 240 mm.',89.90,0,'img/productos/arctic-lf3-240.webp',8);
/*!40000 ALTER TABLE `producto` ENABLE KEYS */;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2026-12-17 18:31:48
