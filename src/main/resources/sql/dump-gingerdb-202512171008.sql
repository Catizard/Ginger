/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19-11.7.2-MariaDB, for osx10.20 (arm64)
--
-- Host: localhost    Database: gingerdb
-- ------------------------------------------------------
-- Server version	11.7.2-MariaDB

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
-- Table structure for table `ir_best_score`
--

DROP TABLE IF EXISTS `ir_best_score`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ir_best_score` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `sha256` text NOT NULL COMMENT 'chart''s sha256 hash',
  `md5` text NOT NULL COMMENT 'chart''s md5 hash',
  `player_id` varchar(15) NOT NULL COMMENT 'player id, need to be used with source',
  `player_name` varchar(128) NOT NULL COMMENT 'player name',
  `clear` int(11) NOT NULL,
  `epg` int(11) NOT NULL,
  `lpg` int(11) NOT NULL,
  `egr` int(11) NOT NULL,
  `lgr` int(11) NOT NULL,
  `egd` int(11) NOT NULL,
  `lgd` int(11) NOT NULL,
  `ebd` int(11) NOT NULL,
  `lbd` int(11) NOT NULL,
  `epr` int(11) NOT NULL,
  `lpr` int(11) NOT NULL,
  `ems` int(11) NOT NULL,
  `lms` int(11) NOT NULL,
  `notes` int(11) NOT NULL,
  `combo` int(11) NOT NULL,
  `minbp` int(11) NOT NULL,
  `device` varchar(15) NOT NULL COMMENT '"KB" | "BM" | "NL"',
  `source` varchar(15) NOT NULL COMMENT '"LR2" | "LR2Oraja" | "LR2ED"',
  `create_time` datetime NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
  `update_time` datetime NOT NULL COMMENT 'update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='IR best score storage for each chart';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lr2ir_cache_history`
--

DROP TABLE IF EXISTS `lr2ir_cache_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `lr2ir_cache_history` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `md5` varchar(128) NOT NULL COMMENT 'md5 hash',
  `player_id` varchar(15) NOT NULL DEFAULT '0' COMMENT 'lr2ir''s player id, default to 0',
  `last_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT 'last query status, 0 as success',
  `fail_count` tinyint(4) NOT NULL DEFAULT 0 COMMENT 'sequential fail query count',
  `source` varchar(15) NOT NULL COMMENT '"score" | "ghost"',
  `create_time` datetime NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
  `update_time` datetime NOT NULL COMMENT 'last update unix timestamp',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='cache history of lr2ir queries';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lr2ir_ghost_data`
--

DROP TABLE IF EXISTS `lr2ir_ghost_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `lr2ir_ghost_data` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `md5` varchar(128) NOT NULL COMMENT 'chart''s md5 hash',
  `player_id` varchar(15) NOT NULL COMMENT 'player id',
  `name` varchar(64) NOT NULL COMMENT 'player''s name',
  `options` int(11) DEFAULT NULL COMMENT 'options',
  `ghost` varchar(256) DEFAULT NULL COMMENT 'encoded ghost data',
  `create_time` datetime NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
  `update_time` datetime NOT NULL COMMENT 'last update time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='lr2ir ghost data storage';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'gingerdb'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2025-12-17 10:08:41
