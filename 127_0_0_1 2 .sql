-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jul 14, 2025 at 07:51 PM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `fitness_tracker_android_ncc`
--
CREATE DATABASE IF NOT EXISTS `fitness_tracker_android_ncc` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `fitness_tracker_android_ncc`;

-- --------------------------------------------------------

--
-- Table structure for table `cycling`
--

CREATE TABLE `cycling` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `distance_km` double DEFAULT 0,
  `avg_speed_kmph` double DEFAULT 0,
  `calories_burned` double DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `cycling`
--

INSERT INTO `cycling` (`id`, `uid`, `start_time`, `end_time`, `distance_km`, `avg_speed_kmph`, `calories_burned`) VALUES
(1, 1, '2025-06-23 12:14:32', '2025-06-23 12:39:42', 0.084101484052837, 0.20050870841863, 234.88671111111);

-- --------------------------------------------------------

--
-- Table structure for table `running`
--

CREATE TABLE `running` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `steps` int(11) DEFAULT 0,
  `distance_km` double DEFAULT 0,
  `calories_burned` double DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `running`
--

INSERT INTO `running` (`id`, `uid`, `start_time`, `end_time`, `steps`, `distance_km`, `calories_burned`) VALUES
(1, 1, '2025-06-23 14:00:18', '2025-06-23 14:00:48', 25, 0.017857142857143, 5.6292016666667);

-- --------------------------------------------------------

--
-- Table structure for table `sessions`
--

CREATE TABLE `sessions` (
  `id` int(11) NOT NULL,
  `uid` int(11) DEFAULT NULL,
  `auth_token` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sessions`
--

INSERT INTO `sessions` (`id`, `uid`, `auth_token`) VALUES
(1, 1, 'c7cdfe85b3259e258e1d563c7f8340bd35ed9b4c48191ea588559d680ea280ff'),
(6, 1, 'b772720d8d290e09f7da1c227d8364f43ee7732d84dd834d335735f1dbaaf919');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `height_in_feet` double DEFAULT NULL,
  `weight_in_pound` double DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `email`, `height_in_feet`, `weight_in_pound`) VALUES
(1, 'Phoenix', '$2y$10$BHo6PGxbv/SyTzxaqhVnFembB5b9ys77OUkOVBs7F5BsOcS7f9BZO', 'heinn2004@gmail.com', 6.2, 142),
(2, 'TestUser', '$2y$10$Vtc6zvpX3b5GviC5ffB6Fu/cUAjb5gGkZu9TDndsvPCZXREUfreve', 'testing@gmail.com', 5.6, 130);

-- --------------------------------------------------------

--
-- Table structure for table `user_targets`
--

CREATE TABLE `user_targets` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `target_calories_kcal` double NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_targets`
--

INSERT INTO `user_targets` (`id`, `uid`, `target_calories_kcal`, `start_date`, `end_date`) VALUES
(1, 1, 50, '2025-07-14', '2025-07-21');

-- --------------------------------------------------------

--
-- Table structure for table `weightlifting`
--

CREATE TABLE `weightlifting` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `total_sets` int(11) DEFAULT 0,
  `total_reps` int(11) DEFAULT 0,
  `max_weight_kg` double DEFAULT 0,
  `calories_burned` double DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `weightlifting`
--

INSERT INTO `weightlifting` (`id`, `uid`, `start_time`, `end_time`, `total_sets`, `total_reps`, `max_weight_kg`, `calories_burned`) VALUES
(1, 1, '2025-06-23 14:03:22', '2025-06-23 14:04:30', 10, 10, 10, 7.8838666666667),
(2, 1, '2025-06-24 10:22:42', '2025-06-24 10:23:45', 10, 10, 20, 6.81361862024);

-- --------------------------------------------------------

--
-- Table structure for table `yoga`
--

CREATE TABLE `yoga` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `pose_count` int(11) DEFAULT 0,
  `difficulty` enum('Beginner','Intermediate','Advanced') DEFAULT 'Beginner',
  `calories_burned` double DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `yoga`
--

INSERT INTO `yoga` (`id`, `uid`, `start_time`, `end_time`, `pose_count`, `difficulty`, `calories_burned`) VALUES
(3, 1, '2025-06-24 09:52:16', '2025-06-24 09:53:19', 19, 'Intermediate', 4.8356);

-- --------------------------------------------------------

--
-- Table structure for table `zumba`
--

CREATE TABLE `zumba` (
  `id` int(11) NOT NULL,
  `uid` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `moves_count` int(11) DEFAULT 0,
  `intensity` enum('Low','Medium','High') DEFAULT 'Medium',
  `calories_burned` double DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `zumba`
--

INSERT INTO `zumba` (`id`, `uid`, `start_time`, `end_time`, `moves_count`, `intensity`, `calories_burned`) VALUES
(1, 1, '2025-06-23 14:01:35', '2025-06-23 14:02:39', 13, 'Medium', 8.9785049306036),
(2, 1, '2025-07-14 10:22:49', '2025-07-14 10:23:14', 10, 'High', 3.7956912284492);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `cycling`
--
ALTER TABLE `cycling`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `running`
--
ALTER TABLE `running`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `sessions`
--
ALTER TABLE `sessions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `user_targets`
--
ALTER TABLE `user_targets`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `weightlifting`
--
ALTER TABLE `weightlifting`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `yoga`
--
ALTER TABLE `yoga`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- Indexes for table `zumba`
--
ALTER TABLE `zumba`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uid` (`uid`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `cycling`
--
ALTER TABLE `cycling`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `running`
--
ALTER TABLE `running`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `sessions`
--
ALTER TABLE `sessions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `user_targets`
--
ALTER TABLE `user_targets`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `weightlifting`
--
ALTER TABLE `weightlifting`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `yoga`
--
ALTER TABLE `yoga`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `zumba`
--
ALTER TABLE `zumba`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `cycling`
--
ALTER TABLE `cycling`
  ADD CONSTRAINT `cycling_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `running`
--
ALTER TABLE `running`
  ADD CONSTRAINT `running_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `sessions`
--
ALTER TABLE `sessions`
  ADD CONSTRAINT `sessions_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`);

--
-- Constraints for table `user_targets`
--
ALTER TABLE `user_targets`
  ADD CONSTRAINT `user_targets_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `weightlifting`
--
ALTER TABLE `weightlifting`
  ADD CONSTRAINT `weightlifting_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `yoga`
--
ALTER TABLE `yoga`
  ADD CONSTRAINT `yoga_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `zumba`
--
ALTER TABLE `zumba`
  ADD CONSTRAINT `zumba_ibfk_1` FOREIGN KEY (`uid`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
