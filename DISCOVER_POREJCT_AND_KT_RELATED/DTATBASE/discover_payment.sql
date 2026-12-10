-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 10, 2026 at 06:18 AM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.0.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `discover_payment`
--

-- --------------------------------------------------------

--
-- Table structure for table `accounts`
--

CREATE TABLE `accounts` (
  `account_id` bigint(20) NOT NULL,
  `account_number` varchar(30) NOT NULL,
  `account_status` varchar(20) NOT NULL,
  `account_type` varchar(20) NOT NULL,
  `balance` decimal(19,2) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `customer_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `accounts`
--

INSERT INTO `accounts` (`account_id`, `account_number`, `account_status`, `account_type`, `balance`, `currency_code`, `customer_id`) VALUES
(3, 'ACC-TEST-2001', 'ACTIVE', 'SAVINGS', 46831.18, 'INR', 2);

-- --------------------------------------------------------

--
-- Table structure for table `account_ledger_entries`
--

CREATE TABLE `account_ledger_entries` (
  `ledger_entry_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `authorization_transaction_id` bigint(20) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `description` varchar(250) NOT NULL,
  `entry_reference` varchar(100) NOT NULL,
  `entry_type` varchar(10) NOT NULL,
  `hold_id` bigint(20) DEFAULT NULL,
  `source_type` varchar(30) NOT NULL,
  `source_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account_ledger_entries`
--

INSERT INTO `account_ledger_entries` (`ledger_entry_id`, `account_id`, `amount`, `authorization_transaction_id`, `created_at`, `currency_code`, `description`, `entry_reference`, `entry_type`, `hold_id`, `source_type`, `source_id`) VALUES
(1, 3, 2000.00, 18, '2026-12-05 15:05:52.000000', 'INR', 'Payment capture for authorization transaction 18', 'CAPTURE-HOLD-5', 'DEBIT', 5, 'CAPTURE', 5),
(2, 3, 100.00, 18, '2026-12-05 15:06:26.000000', 'INR', 'Refund REFUND-16996de0-f830-4776-a6de-6aed5842b353 for authorization transaction 18', 'REFUND-1', 'CREDIT', 5, 'REFUND', 1),
(3, 3, 1900.00, 18, '2026-12-05 15:39:06.000000', 'INR', 'Post-capture reversal POST-REV-LOCAL-001 for authorization 18', 'POST-CAPTURE-REVERSAL-1', 'CREDIT', 5, 'POST_CAPTURE_REVERSAL', 1),
(4, 3, 20.00, 21, '2026-12-06 01:47:23.000000', 'INR', 'Payment capture for authorization transaction 21', 'CAPTURE-HOLD-6', 'DEBIT', 6, 'CAPTURE', 6),
(5, 3, 250.00, 25, '2026-12-06 15:50:56.000000', 'INR', 'Payment capture for authorization transaction 25', 'CAPTURE-HOLD-9', 'DEBIT', 9, 'CAPTURE', 9),
(6, 3, 50.00, 25, '2026-12-06 16:02:38.000000', 'INR', 'Refund POS-REFUND-28001 for authorization transaction 25', 'REFUND-2', 'CREDIT', 9, 'REFUND', 2),
(7, 3, 2948.82, 26, '2026-12-07 23:58:52.000000', 'INR', 'Payment capture for authorization transaction 26', 'CAPTURE-HOLD-10', 'DEBIT', 10, 'CAPTURE', 10);

-- --------------------------------------------------------

--
-- Table structure for table `acquirers`
--

CREATE TABLE `acquirers` (
  `acquirer_id` bigint(20) NOT NULL,
  `acquirer_code` varchar(40) NOT NULL,
  `acquirer_name` varchar(120) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `acquirers`
--

INSERT INTO `acquirers` (`acquirer_id`, `acquirer_code`, `acquirer_name`, `created_at`, `status`) VALUES
(1, 'ACQ-SIM-01', 'Simulator Acquiring Bank', '2026-12-05 16:41:48.000000', 'ACTIVE'),
(2, 'HDFC-SIM-02', 'HDFC_BANK', '2026-12-08 22:24:31.000000', 'ACTIVE'),
(3, 'ACQ-SIM-03', 'ICICI Bank', '2026-12-09 23:27:30.000000', 'ACTIVE');

-- --------------------------------------------------------

--
-- Table structure for table `alert_templates`
--

CREATE TABLE `alert_templates` (
  `template_id` bigint(20) NOT NULL,
  `active` bit(1) NOT NULL,
  `channel` enum('EMAIL_SIMULATED','IN_APP') NOT NULL,
  `event_type` varchar(60) NOT NULL,
  `message_template` varchar(2000) NOT NULL,
  `title_template` varchar(150) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `alert_templates`
--

INSERT INTO `alert_templates` (`template_id`, `active`, `channel`, `event_type`, `message_template`, `title_template`, `updated_at`) VALUES
(1, b'1', 'IN_APP', 'PAYMENT_APPROVED', 'Your payment of {{amount}} {{currency}} at {{merchant}} was approved. Reference: {{reference}}.', 'Payment approved', '2026-12-06 15:00:20.000000'),
(2, b'1', 'EMAIL_SIMULATED', 'REFUND_COMPLETED', 'Hello {{customerName}}, your refund of INR {{amount}} has been processed. Reference: {{referenceId}}', 'Your refund has been processed', '2026-12-06 15:02:31.000000');

-- --------------------------------------------------------

--
-- Table structure for table `app_users`
--

CREATE TABLE `app_users` (
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(160) NOT NULL,
  `enabled` bit(1) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('ADMIN','CUSTOMER','MERCHANT','OPERATIONS') NOT NULL,
  `username` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `app_users`
--

INSERT INTO `app_users` (`user_id`, `created_at`, `email`, `enabled`, `password_hash`, `role`, `username`) VALUES
(1, '2026-12-06 02:08:19.000000', 'customer01@example.com', b'1', '$2a$12$JSW8/Op70TbA17stdwRd4.b1JkJxquU3VIn.m1zCU1.hQa6FW3RpW', 'CUSTOMER', 'customer01'),
(2, '2026-12-06 12:17:11.000000', 'admin@discover.local', b'1', '$2a$12$mLf0pYEa5E3e4aL.0TW9fuF.OWh/Da6qKV4gT.77NTSFxGMM7zYyS', 'ADMIN', 'admin'),
(3, '2026-12-06 12:21:07.000000', 'merchant01@example.com', b'1', '$2a$12$SDAdVE7EuLbvOX6TAgin0OQClcWf6jDwyTAxWIjLBJzm9s4hspL4u', 'MERCHANT', 'merchant01'),
(4, '2026-12-09 22:12:37.000000', 'restaurant@discover.local', b'1', '$2a$12$ETRj7c8bWWS3XabggbjI5e6bhpUJ/LJsjLBqGWG4xvEJqy/r.lghO', 'MERCHANT', 'merchant02'),
(5, '2026-12-09 22:20:28.000000', 'fashion@discover.local', b'1', '$2a$12$9.Vyaz0/asBYRC7ngvOzGOTog/Jvbu9gVXTZt6.t1NjloT7syrS4y', 'MERCHANT', 'merchant03'),
(6, '2026-12-09 22:20:39.000000', 'grocery@discover.local', b'1', '$2a$12$12lHv340YINzwD0O7co1Ju1Sq7rRZOqkMIFHcAekwzn.IQ6RT/NV6', 'MERCHANT', 'merchant04'),
(7, '2026-12-09 22:20:46.000000', 'pharmacy@discover.local', b'1', '$2a$12$nd17v0F5qQhxoAyQxKYRde8Bt95.oPP2am7j28qjjLKqcdakEYn/i', 'MERCHANT', 'merchant05'),
(8, '2026-12-10 00:08:23.000000', 'laluro​​lls@discover.local', b'1', '$2a$10$UfipKFqoVrGHoPNpUTw5nexV50EzwRrxzvWvnKdxoMvXRj0/f9hcO', 'MERCHANT', 'merchant06');

-- --------------------------------------------------------

--
-- Table structure for table `authorization_holds`
--

CREATE TABLE `authorization_holds` (
  `hold_id` bigint(20) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `hold_amount` decimal(19,2) NOT NULL,
  `hold_status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `expires_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `authorization_holds`
--

INSERT INTO `authorization_holds` (`hold_id`, `authorization_transaction_id`, `account_id`, `hold_amount`, `hold_status`, `created_at`, `expires_at`) VALUES
(1, 13, 3, 2000.00, 'EXPIRED', '2026-12-05 18:33:19', '2026-12-05 13:12:20'),
(2, 14, 3, 3000.00, 'EXPIRED', '2026-12-05 18:33:19', '2026-12-05 13:15:08'),
(3, 16, 3, 1500.00, 'RELEASED', '2026-12-04 13:41:06', '2026-12-05 13:41:06'),
(4, 17, 3, 2000.00, 'EXPIRED', '2026-12-06 10:20:08', '2026-12-06 09:30:42'),
(5, 18, 3, 2000.00, 'CAPTURED', '2026-12-05 09:32:33', '2026-12-06 09:32:33'),
(6, 21, 3, 20.00, 'CAPTURED', '2026-12-05 11:47:15', '2026-12-06 11:47:15'),
(7, 22, 3, 20.00, 'EXPIRED', '2026-12-07 18:26:32', '2026-12-06 18:33:19'),
(8, 23, 3, 20.00, 'EXPIRED', '2026-12-07 18:26:32', '2026-12-06 18:34:14'),
(9, 25, 3, 250.00, 'CAPTURED', '2026-12-06 10:20:08', '2026-12-07 10:20:08'),
(10, 26, 3, 2948.82, 'CAPTURED', '2026-12-07 18:26:32', '2026-12-08 18:26:32'),
(11, 27, 3, 2948.82, 'RELEASED', '2026-12-07 18:34:10', '2026-12-08 18:34:10'),
(12, 31, 3, 125.50, 'ACTIVE', '2026-12-09 15:01:32', '2026-12-10 15:01:32'),
(13, 32, 3, 450.00, 'ACTIVE', '2026-12-09 18:30:00', '2026-12-10 18:30:00');

-- --------------------------------------------------------

--
-- Table structure for table `authorization_transactions`
--

CREATE TABLE `authorization_transactions` (
  `authorization_transaction_id` bigint(20) NOT NULL,
  `account_id` bigint(20) DEFAULT NULL,
  `authorization_id` varchar(50) DEFAULT NULL,
  `authorization_status` varchar(20) NOT NULL,
  `card_id` bigint(20) DEFAULT NULL,
  `currency_code` varchar(3) NOT NULL,
  `merchant_category_code` varchar(4) NOT NULL,
  `merchant_id` varchar(50) NOT NULL,
  `processed_at` datetime(6) NOT NULL,
  `response_code` varchar(5) NOT NULL,
  `response_message` varchar(150) NOT NULL,
  `transaction_amount` decimal(19,2) NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `transaction_type` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `authorization_transactions`
--

INSERT INTO `authorization_transactions` (`authorization_transaction_id`, `account_id`, `authorization_id`, `authorization_status`, `card_id`, `currency_code`, `merchant_category_code`, `merchant_id`, `processed_at`, `response_code`, `response_message`, `transaction_amount`, `transaction_reference`, `transaction_type`) VALUES
(1, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MERCHANT-1001', '2026-12-03 00:31:06.000000', '14', 'Invalid card number or token', 2000.00, 'TXN-8ec0e113-f95d-4124-a716-d1605db783b6', 'PURCHASE'),
(2, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MERCHANT-1001', '2026-12-03 00:31:42.000000', '14', 'Invalid card number or token', 2000.00, 'TXN-INVALID-CARD-001', 'PURCHASE'),
(3, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MERCHANT-1001', '2026-12-03 00:35:44.000000', '14', 'Invalid card number or token', 2000.00, 'TXN-7c31197c-d9aa-4f8e-823a-9f49fd1e84fb', 'PURCHASE'),
(4, 3, 'AUTH-1DDC9A99-42A', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-03 00:37:37.000000', '00', 'Approved', 2000.00, 'TXN-54184a8f-a199-4886-9535-2c8e7e3738bf', 'PURCHASE'),
(5, 3, NULL, 'DECLINED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:14:15.000000', '51', 'Insufficient funds', 60000.00, 'TXN-2cefdf4c-1f8c-4280-8154-5e836c90282e', 'PURCHASE'),
(6, 3, 'AUTH-B0EE2B66-2F6', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:56:04.000000', '00', 'Approved', 2000.00, 'TXN-APPROVED-aac5565b-66d7-46bc-92ec-7cc263d87ed2', 'PURCHASE'),
(7, 3, NULL, 'DECLINED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:56:15.000000', '51', 'Insufficient funds', 60000.00, 'TXN-INSUFFICIENT-b6e5a5a0-3bd7-4972-934d-b46271047efd', 'PURCHASE'),
(8, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:56:19.000000', '14', 'Invalid card number or token', 2000.00, 'TXN-INVALID-CARD-f13bd05d-6836-462a-87f1-e7d056b35cf6', 'PURCHASE'),
(9, 3, NULL, 'DECLINED', 2, 'USD', '5411', 'MERCHANT-1001', '2026-12-04 16:56:23.000000', '57', 'Transaction currency is not permitted', 2000.00, 'TXN-CURRENCY-6e98063c-6de7-4705-bd71-097d2a1eb145', 'PURCHASE'),
(10, NULL, NULL, 'DECLINED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:56:33.000000', '05', 'Card is not active', 2000.00, 'TXN-BLOCKED-4d95fb19-b7b1-4b63-914a-84e411a95c45', 'PURCHASE'),
(11, NULL, NULL, 'DECLINED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:56:50.000000', '57', 'Card is not mapped to an account', 2000.00, 'TXN-UNMAPPED-6ae49824-e1c8-419a-9aad-22336b5592ef', 'PURCHASE'),
(12, 3, 'AUTH-C211B4C7-5EE', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-04 16:57:01.000000', '00', 'Approved', 2000.00, 'TXN-DUPLICATE-16f5a0fe-f632-4e8d-a9c1-783c8deb1680', 'PURCHASE'),
(13, 3, 'AUTH-F3828361-1DB', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-POSTMAN-01', '2026-12-04 18:42:19.000000', '00', 'Approved', 2000.00, 'TXN-HOLD-1796389939406', 'PURCHASE'),
(14, 3, 'AUTH-A26F1B21-3C5', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-POSTMAN-02', '2026-12-04 18:45:08.000000', '00', 'Approved', 3000.00, 'TXN-RELEASE-1796390108481', 'PURCHASE'),
(15, 3, NULL, 'DECLINED', 2, 'INR', '5411', 'MERCHANT-POSTMAN-03', '2026-12-04 18:45:46.000000', '51', 'Insufficient available funds', 999999.00, 'TXN-INSUFFICIENT-1796390146748', 'PURCHASE'),
(16, 3, 'AUTH-A620E171-3F9', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-REV-02', '2026-12-04 19:11:06.000000', '00', 'Approved', 1500.00, 'REV-CAPTURE-f456e4fe-673b-417b-afbb-c3b6144eb7e5', 'PURCHASE'),
(17, 3, 'AUTH-8E93DE21-910', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-05 15:00:42.000000', '00', 'Approved', 2000.00, 'TXN-856d4910-47f8-4b86-b720-2aa3aa51e5a3', 'PURCHASE'),
(18, 3, 'AUTH-5AA2BF5A-C83', 'APPROVED', 2, 'INR', '5411', 'MERCHANT-1001', '2026-12-05 15:02:33.000000', '00', 'Approved', 2000.00, 'TXN-4ce76ac7-a876-4bd5-a3bd-d1aa07677af6', 'PURCHASE'),
(19, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-05 16:55:17.000000', '14', 'Invalid card number or token', 2000.00, 'GW-E2E-UNIQUE-001', 'PURCHASE'),
(20, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-05 17:10:16.000000', '14', 'Invalid card number or token', 20.00, 'ISO-123456-1205123456', 'PURCHASE'),
(21, 3, 'AUTH-67AC88A1-432', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-05 17:17:15.000000', '00', 'Approved', 20.00, 'ISO-123457-1205123456', 'PURCHASE'),
(22, 3, 'AUTH-AD434095-BB8', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-06 00:03:19.000000', '00', 'Approved', 20.00, 'ISO-123458-1205123456', 'PURCHASE'),
(23, 3, 'AUTH-3DA27325-006', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-06 00:04:14.000000', '00', 'Approved', 20.00, 'ISO-123459-1205123456', 'PURCHASE'),
(24, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-06 00:07:37.000000', '14', 'Invalid card number or token', 20.00, 'ISO-123459-1205123460', 'PURCHASE'),
(25, 3, 'AUTH-C685B523-12A', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-06 15:50:08.000000', '00', 'Approved', 250.00, 'POS-M27-0002', 'PURCHASE'),
(26, 3, 'AUTH-0B2327AA-5C1', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-07 23:56:32.000000', '00', 'Approved', 2948.82, 'WEB-POS-1796667992288-217', 'PURCHASE'),
(27, 3, 'AUTH-E8AD3EA2-101', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-08 00:04:10.000000', '00', 'Approved', 2948.82, 'WEB-POS-1796668450829-622', 'PURCHASE'),
(28, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-09 20:22:36.000000', '14', 'Invalid card number or token', 125.50, 'AUTH-1796816129331', 'PURCHASE'),
(29, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-09 20:23:10.000000', '14', 'Invalid card number or token', 125.50, 'AUTH-1796816129332', 'PURCHASE'),
(30, NULL, NULL, 'DECLINED', NULL, 'INR', '5411', 'MER-1001', '2026-12-09 20:30:39.000000', '14', 'Invalid card number or token', 125.50, 'AUTH-1796816155531', 'PURCHASE'),
(31, 3, 'AUTH-7DDBCCB6-1F3', 'APPROVED', 2, 'INR', '5411', 'MER-1001', '2026-12-09 20:31:32.000000', '00', 'Approved', 125.50, 'AUTH-1797816129331', 'PURCHASE'),
(32, 3, 'AUTH-3A6AB815-659', 'APPROVED', 2, 'INR', '5812', 'MER-1006', '2026-12-10 00:00:00.000000', '00', 'Approved', 450.00, 'GW-LALU-002', 'PURCHASE');

-- --------------------------------------------------------

--
-- Table structure for table `cards`
--

CREATE TABLE `cards` (
  `card_id` bigint(20) NOT NULL,
  `card_status` varchar(20) NOT NULL,
  `card_token` varchar(100) NOT NULL,
  `card_type` varchar(20) NOT NULL,
  `expiry_month` int(11) NOT NULL,
  `expiry_year` int(11) NOT NULL,
  `masked_card_number` varchar(25) NOT NULL,
  `customer_id` bigint(20) NOT NULL,
  `account_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `cards`
--

INSERT INTO `cards` (`card_id`, `card_status`, `card_token`, `card_type`, `expiry_month`, `expiry_year`, `masked_card_number`, `customer_id`, `account_id`) VALUES
(2, 'ACTIVE', 'TOKEN-302fd10f-912b-4e72-9729-78e62f70c40c', 'CREDIT', 12, 2029, '**** **** **** 1111', 2, 3);

-- --------------------------------------------------------

--
-- Table structure for table `chargebacks`
--

CREATE TABLE `chargebacks` (
  `chargeback_id` bigint(20) NOT NULL,
  `chargeback_amount` decimal(19,2) NOT NULL,
  `chargeback_reference` varchar(80) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `dispute_id` bigint(20) NOT NULL,
  `status` varchar(30) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `chargebacks`
--

INSERT INTO `chargebacks` (`chargeback_id`, `chargeback_amount`, `chargeback_reference`, `created_at`, `dispute_id`, `status`, `updated_at`) VALUES
(1, 20.00, 'CB-1BA0250F-6A9', '2026-12-06 01:50:00.000000', 1, 'WON_BY_MERCHANT', '2026-12-06 01:50:49.000000');

-- --------------------------------------------------------

--
-- Table structure for table `clearing_batches`
--

CREATE TABLE `clearing_batches` (
  `clearing_batch_id` bigint(20) NOT NULL,
  `batch_reference` varchar(80) NOT NULL,
  `batch_status` varchar(30) NOT NULL,
  `clearing_date` date NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `record_count` int(11) NOT NULL,
  `total_amount` decimal(19,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `clearing_batches`
--

INSERT INTO `clearing_batches` (`clearing_batch_id`, `batch_reference`, `batch_status`, `clearing_date`, `created_at`, `currency_code`, `record_count`, `total_amount`) VALUES
(1, 'CLR-POSTMAN-1796498521903', 'GENERATED', '2026-12-05', '2026-12-06 00:52:02.000000', 'INR', 1, 2000.00);

-- --------------------------------------------------------

--
-- Table structure for table `clearing_records`
--

CREATE TABLE `clearing_records` (
  `clearing_record_id` bigint(20) NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `capture_ledger_entry_id` bigint(20) NOT NULL,
  `capture_reference` varchar(100) NOT NULL,
  `captured_at` datetime(6) NOT NULL,
  `clearing_batch_id` bigint(20) NOT NULL,
  `clearing_record_reference` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `hold_id` bigint(20) NOT NULL,
  `merchant_id` varchar(50) NOT NULL,
  `record_status` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `clearing_records`
--

INSERT INTO `clearing_records` (`clearing_record_id`, `amount`, `authorization_transaction_id`, `capture_ledger_entry_id`, `capture_reference`, `captured_at`, `clearing_batch_id`, `clearing_record_reference`, `created_at`, `currency_code`, `hold_id`, `merchant_id`, `record_status`) VALUES
(1, 2000.00, 18, 1, 'CAPTURE-HOLD-5', '2026-12-05 15:05:52.000000', 1, 'CLR-1-1', '2026-12-06 00:52:02.000000', 'INR', 5, 'MER-1001', 'SETTLED');

-- --------------------------------------------------------

--
-- Table structure for table `customers`
--

CREATE TABLE `customers` (
  `customer_id` bigint(20) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `first_name` varchar(255) DEFAULT NULL,
  `last_name` varchar(255) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `customers`
--

INSERT INTO `customers` (`customer_id`, `email`, `first_name`, `last_name`, `phone_number`) VALUES
(2, 'aarav.sharma@example.com', 'Aarav', 'Sharma', '9876543210');

-- --------------------------------------------------------

--
-- Table structure for table `customer_alert_preferences`
--

CREATE TABLE `customer_alert_preferences` (
  `preference_id` bigint(20) NOT NULL,
  `enabled` bit(1) NOT NULL,
  `event_type` varchar(60) NOT NULL,
  `preferred_channel` enum('EMAIL_SIMULATED','IN_APP') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `username` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `customer_alert_preferences`
--

INSERT INTO `customer_alert_preferences` (`preference_id`, `enabled`, `event_type`, `preferred_channel`, `updated_at`, `username`) VALUES
(1, b'1', 'PAYMENT_APPROVED', 'IN_APP', '2026-12-06 15:00:27.000000', 'admin'),
(2, b'1', 'REFUND_COMPLETED', 'EMAIL_SIMULATED', '2026-12-06 15:00:44.000000', 'admin'),
(3, b'1', 'REFUND_COMPLETED', 'EMAIL_SIMULATED', '2026-12-06 15:08:50.861463', 'customer01');

-- --------------------------------------------------------

--
-- Table structure for table `dispute_cases`
--

CREATE TABLE `dispute_cases` (
  `dispute_id` bigint(20) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `cardholder_explanation` varchar(1000) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `dispute_reference` varchar(80) NOT NULL,
  `disputed_amount` decimal(19,2) NOT NULL,
  `reason_code` varchar(40) NOT NULL,
  `resolution` varchar(1000) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` varchar(30) NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `dispute_cases`
--

INSERT INTO `dispute_cases` (`dispute_id`, `authorization_transaction_id`, `cardholder_explanation`, `created_at`, `currency_code`, `dispute_reference`, `disputed_amount`, `reason_code`, `resolution`, `resolved_at`, `status`, `transaction_reference`, `updated_at`) VALUES
(1, 21, 'Cardholder reports that the order was not delivered.', '2026-12-06 01:50:00.000000', 'INR', 'DSP-DB21D5E4-6BE', 20.00, 'GOODS_NOT_RECEIVED', 'Delivery evidence supports the merchant response.', '2026-12-06 01:50:49.000000', 'WON_BY_MERCHANT', 'ISO-123457-1205123456', '2026-12-06 01:50:49.000000');

-- --------------------------------------------------------

--
-- Table structure for table `dispute_evidence`
--

CREATE TABLE `dispute_evidence` (
  `evidence_id` bigint(20) NOT NULL,
  `description` varchar(1000) NOT NULL,
  `dispute_id` bigint(20) NOT NULL,
  `document_reference` varchar(250) DEFAULT NULL,
  `evidence_type` varchar(50) NOT NULL,
  `submitted_at` datetime(6) NOT NULL,
  `submitted_by` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `dispute_evidence`
--

INSERT INTO `dispute_evidence` (`evidence_id`, `description`, `dispute_id`, `document_reference`, `evidence_type`, `submitted_at`, `submitted_by`) VALUES
(1, 'Courier tracking shows delivery completed and recipient confirmation recorded.', 1, 'DOC-DELIVERY-001', 'DELIVERY_CONFIRMATION', '2026-12-06 01:50:23.000000', 'MERCHANT');

-- --------------------------------------------------------

--
-- Table structure for table `dispute_status_history`
--

CREATE TABLE `dispute_status_history` (
  `history_id` bigint(20) NOT NULL,
  `changed_at` datetime(6) NOT NULL,
  `changed_by` varchar(50) NOT NULL,
  `dispute_id` bigint(20) NOT NULL,
  `from_status` varchar(30) DEFAULT NULL,
  `notes` varchar(1000) DEFAULT NULL,
  `to_status` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `dispute_status_history`
--

INSERT INTO `dispute_status_history` (`history_id`, `changed_at`, `changed_by`, `dispute_id`, `from_status`, `notes`, `to_status`) VALUES
(1, '2026-12-06 01:50:00.000000', 'CARDHOLDER', 1, NULL, 'Dispute created', 'OPEN'),
(2, '2026-12-06 01:50:35.000000', 'MERCHANT', 1, 'OPEN', 'Merchant submits delivery evidence for review.', 'EVIDENCE_SUBMITTED'),
(3, '2026-12-06 01:50:44.000000', 'NETWORK_REVIEWER', 1, 'EVIDENCE_SUBMITTED', 'Evidence package received; review started.', 'UNDER_REVIEW'),
(4, '2026-12-06 01:50:49.000000', 'NETWORK_REVIEWER', 1, 'UNDER_REVIEW', 'Delivery evidence supports the merchant response.', 'WON_BY_MERCHANT');

-- --------------------------------------------------------

--
-- Table structure for table `manual_review_audit`
--

CREATE TABLE `manual_review_audit` (
  `review_audit_id` bigint(20) NOT NULL,
  `action` varchar(50) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `details` varchar(1500) DEFAULT NULL,
  `performed_by` varchar(80) NOT NULL,
  `review_case_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `manual_review_audit`
--

INSERT INTO `manual_review_audit` (`review_audit_id`, `action`, `created_at`, `details`, `performed_by`, `review_case_id`) VALUES
(1, 'CASE_CREATED', '2026-12-06 13:28:23.000000', 'Created from risk assessment 1', 'admin', 1),
(2, 'NOTE_ADDED', '2026-12-06 13:28:54.000000', 'Investigation note added', 'admin', 1),
(3, 'EVIDENCE_ADDED', '2026-12-06 13:29:07.000000', 'Evidence reference added: DELIVERY_PROOF', 'admin', 1);

-- --------------------------------------------------------

--
-- Table structure for table `manual_review_cases`
--

CREATE TABLE `manual_review_cases` (
  `review_case_id` bigint(20) NOT NULL,
  `assigned_to_username` varchar(80) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `resolution_note` varchar(1000) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `risk_assessment_id` bigint(20) NOT NULL,
  `case_status` enum('APPROVED','DECLINED','IN_PROGRESS','OPEN') NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `manual_review_cases`
--

INSERT INTO `manual_review_cases` (`review_case_id`, `assigned_to_username`, `created_at`, `resolution_note`, `resolved_at`, `risk_assessment_id`, `case_status`, `transaction_reference`, `updated_at`) VALUES
(1, NULL, '2026-12-06 13:28:23.000000', NULL, NULL, 1, 'OPEN', 'RISK-LOW-001', '2026-12-06 13:28:23.000000');

-- --------------------------------------------------------

--
-- Table structure for table `manual_review_evidence`
--

CREATE TABLE `manual_review_evidence` (
  `review_evidence_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(1000) NOT NULL,
  `document_reference` varchar(255) DEFAULT NULL,
  `evidence_type` varchar(50) NOT NULL,
  `review_case_id` bigint(20) NOT NULL,
  `submitted_by` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `manual_review_evidence`
--

INSERT INTO `manual_review_evidence` (`review_evidence_id`, `created_at`, `description`, `document_reference`, `evidence_type`, `review_case_id`, `submitted_by`) VALUES
(1, '2026-12-06 13:29:07.000000', 'Merchant supplied a delivery confirmation for investigation.', 'DOC-CASE-23001', 'DELIVERY_PROOF', 1, 'admin');

-- --------------------------------------------------------

--
-- Table structure for table `manual_review_notes`
--

CREATE TABLE `manual_review_notes` (
  `review_note_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(80) NOT NULL,
  `note_text` varchar(2000) NOT NULL,
  `review_case_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `manual_review_notes`
--

INSERT INTO `manual_review_notes` (`review_note_id`, `created_at`, `created_by`, `note_text`, `review_case_id`) VALUES
(1, '2026-12-06 13:28:54.000000', 'admin', 'Reviewed transaction context and merchant details. Requesting delivery confirmation.', 1);

-- --------------------------------------------------------

--
-- Table structure for table `merchants`
--

CREATE TABLE `merchants` (
  `merchant_id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `display_name` varchar(150) NOT NULL,
  `legal_name` varchar(150) NOT NULL,
  `mcc` varchar(4) NOT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `merchants`
--

INSERT INTO `merchants` (`merchant_id`, `created_at`, `display_name`, `legal_name`, `mcc`, `merchant_code`, `status`) VALUES
(1, '2026-12-05 15:58:12.000000', 'ABC Retail Updated', 'ABC Retail Private Limited', '5411', 'MER-1001', 'ACTIVE'),
(2, '2026-12-09 22:16:01.000000', 'Discover Restaurant', 'Discover Restaurant Private Limited', '5812', 'MER-1002', 'ACTIVE'),
(3, '2026-12-09 22:16:16.000000', 'Discover Fashion', 'Discover Fashion Private Limited', '5651', 'MER-1003', 'ACTIVE'),
(4, '2026-12-09 22:16:21.000000', 'Discover Grocery', 'Discover Grocery Private Limited', '5411', 'MER-1004', 'ACTIVE'),
(5, '2026-12-09 22:16:25.000000', 'Discover Pharmacy', 'Discover Pharmacy Private Limited', '5912', 'MER-1005', 'ACTIVE'),
(6, '2026-12-09 23:22:44.000000', 'Lalu Rolls', 'Lalu Fast Food Bistupur', '5812', 'MER-1006', 'ACTIVE');

-- --------------------------------------------------------

--
-- Table structure for table `merchant_stores`
--

CREATE TABLE `merchant_stores` (
  `store_id` bigint(20) NOT NULL,
  `address_line` varchar(200) NOT NULL,
  `city` varchar(80) NOT NULL,
  `country_code` varchar(3) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `state` varchar(80) NOT NULL,
  `status` varchar(20) NOT NULL,
  `store_code` varchar(40) NOT NULL,
  `store_name` varchar(120) NOT NULL,
  `merchant_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `merchant_stores`
--

INSERT INTO `merchant_stores` (`store_id`, `address_line`, `city`, `country_code`, `created_at`, `state`, `status`, `store_code`, `store_name`, `merchant_id`) VALUES
(1, 'FC Road', 'Pune', 'IND', '2026-12-05 15:58:40.000000', 'Maharashtra', 'ACTIVE', 'STORE-PUNE-001', 'Pune Main Store', 1),
(2, 'Bistupur Main Road', 'Jamshedpur', 'IND', '2026-12-09 23:24:41.000000', 'Jharkhand', 'ACTIVE', 'STORE-JSR-001', 'Lalu Rolls Bistupur', 1),
(3, 'Bistupur Main Road', 'Jamshedpur', 'IND', '2026-12-09 23:46:28.000000', 'Jharkhand', 'ACTIVE', 'STORE-JSR-002', 'Lalu Rolls Bistupur', 1),
(4, 'Bistupur Main Road', 'Jamshedpur', 'IND', '2026-12-09 23:48:22.000000', 'Jharkhand', 'ACTIVE', 'STORE-JSR-003', 'Lalu Rolls Bistupur', 6);

-- --------------------------------------------------------

--
-- Table structure for table `merchant_user_mappings`
--

CREATE TABLE `merchant_user_mappings` (
  `mapping_id` bigint(20) NOT NULL,
  `username` varchar(80) NOT NULL,
  `merchant_id` bigint(20) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `merchant_user_mappings`
--

INSERT INTO `merchant_user_mappings` (`mapping_id`, `username`, `merchant_id`, `status`, `created_at`) VALUES
(1, 'merchant01', 1, 'ACTIVE', '2026-12-06 15:22:25.000000'),
(2, 'merchant02', 2, 'ACTIVE', '2026-12-09 22:18:58.000000'),
(3, 'merchant03', 3, 'ACTIVE', '2026-12-09 22:21:34.000000'),
(4, 'merchant04', 4, 'ACTIVE', '2026-12-09 22:21:38.000000'),
(5, 'merchant05', 5, 'ACTIVE', '2026-12-09 22:21:42.000000'),
(6, 'merchant06', 6, 'ACTIVE', '2026-12-10 00:11:32.126396');

-- --------------------------------------------------------

--
-- Table structure for table `notification_event_log`
--

CREATE TABLE `notification_event_log` (
  `event_log_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `event_type` varchar(60) NOT NULL,
  `payload_summary` varchar(2000) DEFAULT NULL,
  `published_by` varchar(80) NOT NULL,
  `source_id` varchar(100) DEFAULT NULL,
  `source_type` varchar(60) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `notification_event_log`
--

INSERT INTO `notification_event_log` (`event_log_id`, `created_at`, `event_type`, `payload_summary`, `published_by`, `source_id`, `source_type`) VALUES
(1, '2026-12-06 13:33:58.000000', 'MANUAL_REVIEW_CASE_ASSIGNED', 'A review case has been assigned | A manual review case has been assigned to your operations queue.', 'admin', '1', 'REVIEW_CASE');

-- --------------------------------------------------------

--
-- Table structure for table `payment_networks`
--

CREATE TABLE `payment_networks` (
  `network_id` bigint(20) NOT NULL,
  `network_code` varchar(40) NOT NULL,
  `network_name` varchar(100) NOT NULL,
  `status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `payment_networks`
--

INSERT INTO `payment_networks` (`network_id`, `network_code`, `network_name`, `status`) VALUES
(1, 'DISCOVER-SIM', 'Discover Network Simulator', 'ACTIVE');

-- --------------------------------------------------------

--
-- Table structure for table `payment_refunds`
--

CREATE TABLE `payment_refunds` (
  `refund_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `hold_id` bigint(20) NOT NULL,
  `refund_amount` decimal(19,2) NOT NULL,
  `refund_reason` varchar(250) NOT NULL,
  `refund_reference` varchar(100) NOT NULL,
  `refund_status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `payment_refunds`
--

INSERT INTO `payment_refunds` (`refund_id`, `account_id`, `authorization_transaction_id`, `created_at`, `hold_id`, `refund_amount`, `refund_reason`, `refund_reference`, `refund_status`) VALUES
(1, 3, 18, '2026-12-05 15:06:26.000000', 5, 100.00, 'Customer refund - simulator test', 'REFUND-16996de0-f830-4776-a6de-6aed5842b353', 'COMPLETED'),
(2, 3, 25, '2026-12-06 16:02:38.000000', 9, 50.00, 'Customer returned one item', 'POS-REFUND-28001', 'COMPLETED');

-- --------------------------------------------------------

--
-- Table structure for table `payment_reversals`
--

CREATE TABLE `payment_reversals` (
  `reversal_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `hold_id` bigint(20) NOT NULL,
  `reversal_amount` decimal(19,2) NOT NULL,
  `reversal_reason` varchar(250) NOT NULL,
  `reversal_reference` varchar(100) NOT NULL,
  `reversal_status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `payment_reversals`
--

INSERT INTO `payment_reversals` (`reversal_id`, `account_id`, `authorization_transaction_id`, `created_at`, `hold_id`, `reversal_amount`, `reversal_reason`, `reversal_reference`, `reversal_status`) VALUES
(1, 3, 16, '2026-12-04 19:11:18.000000', 3, 1500.00, 'Captured hold reversal negative test', 'REV-CAPTURED-80f8182f-f01b-47fb-bd92-208c7b8feac0', 'COMPLETED');

-- --------------------------------------------------------

--
-- Table structure for table `post_capture_reversals`
--

CREATE TABLE `post_capture_reversals` (
  `post_capture_reversal_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `authorization_transaction_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `hold_id` bigint(20) NOT NULL,
  `reversal_amount` decimal(19,2) NOT NULL,
  `reversal_reason` varchar(250) NOT NULL,
  `reversal_reference` varchar(100) NOT NULL,
  `reversal_status` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `post_capture_reversals`
--

INSERT INTO `post_capture_reversals` (`post_capture_reversal_id`, `account_id`, `authorization_transaction_id`, `created_at`, `hold_id`, `reversal_amount`, `reversal_reason`, `reversal_reference`, `reversal_status`) VALUES
(1, 3, 18, '2026-12-05 15:39:06.000000', 5, 1900.00, 'Merchant cancelled after capture', 'POST-REV-LOCAL-001', 'COMPLETED');

-- --------------------------------------------------------

--
-- Table structure for table `pos_cash_movements`
--

CREATE TABLE `pos_cash_movements` (
  `cash_movement_id` bigint(20) NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `movement_type` varchar(20) NOT NULL,
  `reason` varchar(250) NOT NULL,
  `recorded_by` varchar(80) NOT NULL,
  `shift_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pos_cash_movements`
--

INSERT INTO `pos_cash_movements` (`cash_movement_id`, `amount`, `created_at`, `movement_type`, `reason`, `recorded_by`, `shift_id`) VALUES
(1, 8000.00, '2026-12-06 22:47:28.000000', 'CASH_IN', 'Cash sales entered by cashier', 'merchant01', 1),
(2, 500.00, '2026-12-06 22:47:34.000000', 'CASH_OUT', 'Cash refund paid from drawer', 'merchant01', 1);

-- --------------------------------------------------------

--
-- Table structure for table `pos_cash_sales`
--

CREATE TABLE `pos_cash_sales` (
  `cash_sale_id` bigint(20) NOT NULL,
  `amount_tendered` decimal(19,2) NOT NULL,
  `change_due` decimal(19,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `sale_amount` decimal(19,2) NOT NULL,
  `shift_id` bigint(20) NOT NULL,
  `status` varchar(20) NOT NULL,
  `terminal_code` varchar(40) NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `username` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pos_cash_sales`
--

INSERT INTO `pos_cash_sales` (`cash_sale_id`, `amount_tendered`, `change_due`, `created_at`, `currency_code`, `merchant_code`, `sale_amount`, `shift_id`, `status`, `terminal_code`, `transaction_reference`, `username`) VALUES
(1, 1000.00, 250.00, '2026-12-06 23:28:02.000000', 'INR', 'MER-1001', 750.00, 2, 'COMPLETED', 'POS-PUNE-001', 'CASH-M31-0001', 'merchant01'),
(2, 5897.64, 0.00, '2026-12-07 23:49:46.000000', 'INR', 'MER-1001', 5897.64, 2, 'COMPLETED', 'POS-PUNE-001', 'WEB-CASH-1796667586693-958', 'merchant01'),
(3, 6605.64, 0.00, '2026-12-09 21:59:59.000000', 'INR', 'MER-1001', 6605.64, 2, 'COMPLETED', 'POS-PUNE-001', 'WEB-CASH-1796833799929-5', 'merchant01');

-- --------------------------------------------------------

--
-- Table structure for table `pos_payments`
--

CREATE TABLE `pos_payments` (
  `pos_payment_id` bigint(20) NOT NULL,
  `amount` decimal(19,2) NOT NULL,
  `authorization_transaction_id` bigint(20) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(80) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `hold_id` bigint(20) DEFAULT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `message` varchar(1000) DEFAULT NULL,
  `status` varchar(24) NOT NULL,
  `terminal_code` varchar(40) NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pos_payments`
--

INSERT INTO `pos_payments` (`pos_payment_id`, `amount`, `authorization_transaction_id`, `created_at`, `created_by`, `currency_code`, `hold_id`, `merchant_code`, `message`, `status`, `terminal_code`, `transaction_reference`, `updated_at`) VALUES
(1, 250.00, 25, '2026-12-06 15:50:08.000000', 'merchant01', 'INR', 9, 'MER-1001', 'Partial refund processed successfully', 'PARTIALLY_REFUNDED', 'POS-PUNE-001', 'POS-M27-0002', '2026-12-06 16:02:39.000000'),
(2, 2948.82, 26, '2026-12-07 23:56:32.000000', 'merchant01', 'INR', 10, 'MER-1001', 'Payment captured successfully', 'CAPTURED', 'POS-PUNE-001', 'WEB-POS-1796667992288-217', '2026-12-07 23:58:52.000000'),
(3, 2948.82, 27, '2026-12-08 00:04:10.000000', 'merchant01', 'INR', 11, 'MER-1001', 'Authorization hold released; payment cancelled before capture', 'CANCELLED', 'POS-PUNE-001', 'WEB-POS-1796668450829-622', '2026-12-08 00:04:53.000000');

-- --------------------------------------------------------

--
-- Table structure for table `pos_shifts`
--

CREATE TABLE `pos_shifts` (
  `shift_id` bigint(20) NOT NULL,
  `closed_at` datetime(6) DEFAULT NULL,
  `closing_note` varchar(500) DEFAULT NULL,
  `currency_code` varchar(3) NOT NULL,
  `declared_closing_cash` decimal(19,2) DEFAULT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `opened_at` datetime(6) NOT NULL,
  `opening_cash` decimal(19,2) NOT NULL,
  `opening_note` varchar(500) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `terminal_code` varchar(40) NOT NULL,
  `username` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pos_shifts`
--

INSERT INTO `pos_shifts` (`shift_id`, `closed_at`, `closing_note`, `currency_code`, `declared_closing_cash`, `merchant_code`, `opened_at`, `opening_cash`, `opening_note`, `status`, `terminal_code`, `username`) VALUES
(1, '2026-12-06 22:47:51.000000', 'Drawer counted and handed over', 'INR', 12500.00, 'MER-1001', '2026-12-06 22:47:16.000000', 5000.00, 'Morning shift opening float', 'CLOSED', 'POS-PUNE-001', 'merchant01'),
(2, NULL, NULL, 'INR', NULL, 'MER-1001', '2026-12-06 23:24:35.000000', 5000.00, 'Morning shift opening float', 'OPEN', 'POS-PUNE-001', 'merchant01');

-- --------------------------------------------------------

--
-- Table structure for table `pos_terminals`
--

CREATE TABLE `pos_terminals` (
  `terminal_id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `terminal_code` varchar(40) NOT NULL,
  `terminal_name` varchar(100) NOT NULL,
  `terminal_type` varchar(30) NOT NULL,
  `store_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pos_terminals`
--

INSERT INTO `pos_terminals` (`terminal_id`, `created_at`, `status`, `terminal_code`, `terminal_name`, `terminal_type`, `store_id`) VALUES
(1, '2026-12-05 15:58:53.000000', 'ACTIVE', 'POS-PUNE-001', 'Pune Counter 1', 'SMART_POS', 1),
(2, '2026-12-09 23:26:11.000000', 'ACTIVE', 'POS-JSR-001', 'Lalu Rolls Counter 1', 'SMART_POS', 1),
(3, '2026-12-09 23:49:28.000000', 'ACTIVE', 'POS-JSR-002', 'Lalu Rolls Counter 1', 'SMART_POS', 4);

-- --------------------------------------------------------

--
-- Table structure for table `reconciliation_items`
--

CREATE TABLE `reconciliation_items` (
  `reconciliation_item_id` bigint(20) NOT NULL,
  `actual_amount` decimal(19,2) DEFAULT NULL,
  `check_type` varchar(50) NOT NULL,
  `clearing_record_id` bigint(20) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) DEFAULT NULL,
  `description` varchar(500) NOT NULL,
  `expected_amount` decimal(19,2) DEFAULT NULL,
  `reconciliation_run_id` bigint(20) NOT NULL,
  `result_status` varchar(20) NOT NULL,
  `settlement_record_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `reconciliation_items`
--

INSERT INTO `reconciliation_items` (`reconciliation_item_id`, `actual_amount`, `check_type`, `clearing_record_id`, `created_at`, `currency_code`, `description`, `expected_amount`, `reconciliation_run_id`, `result_status`, `settlement_record_id`) VALUES
(1, NULL, 'SETTLEMENT_STATUS', 1, '2026-12-06 01:29:51.000000', 'INR', 'Settlement record and clearing record are both SETTLED', NULL, 1, 'MATCHED', 1),
(2, 2000.00, 'CLEARING_SETTLEMENT_AMOUNT', 1, '2026-12-06 01:29:51.000000', 'INR', 'Settlement gross amount matches clearing amount', 2000.00, 1, 'MATCHED', 1),
(3, NULL, 'DUPLICATE_AUTHORIZATION', 1, '2026-12-06 01:29:51.000000', 'INR', 'Authorization transaction appears only once in this settlement batch', NULL, 1, 'MATCHED', 1),
(4, NULL, 'DUPLICATE_CAPTURE_LEDGER', 1, '2026-12-06 01:29:51.000000', 'INR', 'Capture ledger entry appears only once in this settlement batch', NULL, 1, 'MATCHED', 1),
(5, NULL, 'CURRENCY_MATCH', 1, '2026-12-06 01:29:51.000000', 'INR', 'Clearing record currency matches settlement batch currency', NULL, 1, 'MATCHED', 1),
(6, 2000.00, 'CAPTURE_LEDGER_MATCH', 1, '2026-12-06 01:29:51.000000', 'INR', 'Capture ledger entry matches clearing record', 2000.00, 1, 'MATCHED', 1),
(7, 2000.00, 'AUTHORIZATION_MATCH', 1, '2026-12-06 01:29:51.000000', 'INR', 'Approved authorization amount and currency match clearing record', 2000.00, 1, 'MATCHED', 1),
(8, 1.00, 'BATCH_RECORD_COUNT', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch record count matches its settlement records', 1.00, 1, 'MATCHED', NULL),
(9, 1.00, 'DUPLICATE_CLEARING_RECORD', NULL, '2026-12-06 01:29:51.000000', NULL, 'No clearing record is repeated in this settlement batch', 1.00, 1, 'MATCHED', NULL),
(10, 2000.00, 'BATCH_GROSS_TOTAL', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch total matches sum of settlement records', 2000.00, 1, 'MATCHED', NULL),
(11, 10.00, 'BATCH_ACQUIRER_FEE_TOTAL', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch total matches sum of settlement records', 10.00, 1, 'MATCHED', NULL),
(12, 4.00, 'BATCH_NETWORK_FEE_TOTAL', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch total matches sum of settlement records', 4.00, 1, 'MATCHED', NULL),
(13, 2.52, 'BATCH_TAX_TOTAL', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch total matches sum of settlement records', 2.52, 1, 'MATCHED', NULL),
(14, 1983.48, 'BATCH_NET_TOTAL', NULL, '2026-12-06 01:29:51.000000', 'INR', 'Settlement batch total matches sum of settlement records', 1983.48, 1, 'MATCHED', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `reconciliation_runs`
--

CREATE TABLE `reconciliation_runs` (
  `reconciliation_run_id` bigint(20) NOT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `exception_checks` int(11) NOT NULL,
  `matched_checks` int(11) NOT NULL,
  `run_reference` varchar(100) NOT NULL,
  `run_status` varchar(20) NOT NULL,
  `settlement_batch_id` bigint(20) NOT NULL,
  `total_checks` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `reconciliation_runs`
--

INSERT INTO `reconciliation_runs` (`reconciliation_run_id`, `completed_at`, `created_at`, `exception_checks`, `matched_checks`, `run_reference`, `run_status`, `settlement_batch_id`, `total_checks`) VALUES
(1, '2026-12-06 01:29:51.000000', '2026-12-06 01:29:51.000000', 0, 14, 'REC-3146da2a-b7a8-4bbd-ad11-169f5d62436d', 'MATCHED', 1, 14);

-- --------------------------------------------------------

--
-- Table structure for table `risk_assessments`
--

CREATE TABLE `risk_assessments` (
  `risk_assessment_id` bigint(20) NOT NULL,
  `assessed_at` datetime(6) NOT NULL,
  `card_id` bigint(20) DEFAULT NULL,
  `currency_code` varchar(3) NOT NULL,
  `merchant_category_code` varchar(4) NOT NULL,
  `merchant_id` varchar(50) NOT NULL,
  `risk_decision` enum('APPROVE','DECLINE','REVIEW') NOT NULL,
  `risk_factors` text NOT NULL,
  `risk_level` enum('HIGH','LOW','MEDIUM') NOT NULL,
  `risk_score` int(11) NOT NULL,
  `transaction_amount` decimal(19,2) NOT NULL,
  `transaction_reference` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `risk_assessments`
--

INSERT INTO `risk_assessments` (`risk_assessment_id`, `assessed_at`, `card_id`, `currency_code`, `merchant_category_code`, `merchant_id`, `risk_decision`, `risk_factors`, `risk_level`, `risk_score`, `transaction_amount`, `transaction_reference`) VALUES
(1, '2026-12-06 12:28:36.000000', NULL, 'INR', '5411', 'MERCHANT-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 150.00, 'RISK-LOW-001'),
(2, '2026-12-06 12:28:46.000000', NULL, 'INR', '5411', 'MERCHANT-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED|ELEVATED_TRANSACTION_AMOUNT', 'MEDIUM', 55, 30000.00, 'RISK-MED-001'),
(3, '2026-12-06 12:28:52.000000', NULL, 'INR', '5411', 'MERCHANT-1001', 'DECLINE', 'CARD_TOKEN_NOT_RECOGNIZED|HIGH_TRANSACTION_AMOUNT', 'HIGH', 80, 150000.00, 'RISK-HIGH-001'),
(4, '2026-12-06 12:29:02.000000', NULL, 'INR', '5411', 'MERCHANT-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 150.00, 'RISK-UNKNOWN-001'),
(5, '2026-12-06 12:29:08.000000', NULL, 'INR', '7995', 'MERCHANT-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED|CONFIGURED_ELEVATED_MCC', 'MEDIUM', 50, 150.00, 'RISK-MCC-001'),
(6, '2026-12-06 13:19:05.000000', NULL, 'INR', '5411', 'MER-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 150.00, 'M22-LOW-'),
(7, '2026-12-06 15:50:07.000000', 2, 'INR', '5411', 'MER-1001', 'APPROVE', 'NO_CONFIGURED_RISK_RULES_TRIGGERED', 'LOW', 0, 250.00, 'POS-M27-0002'),
(8, '2026-12-07 23:56:32.000000', 2, 'INR', '5411', 'MER-1001', 'APPROVE', 'NO_CONFIGURED_RISK_RULES_TRIGGERED', 'LOW', 0, 2948.82, 'WEB-POS-1796667992288-217'),
(9, '2026-12-08 00:04:10.000000', 2, 'INR', '5411', 'MER-1001', 'APPROVE', 'NO_CONFIGURED_RISK_RULES_TRIGGERED', 'LOW', 0, 2948.82, 'WEB-POS-1796668450829-622'),
(10, '2026-12-08 23:23:20.000000', NULL, 'INR', '5411', 'MER-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 125.50, 'AUTH-1796752315234'),
(11, '2026-12-09 22:36:21.000000', NULL, 'INR', '5411', 'MER-1001', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 125.50, 'GW-1796835573571'),
(12, '2026-12-09 23:50:40.000000', NULL, 'INR', '5812', 'MER-1006', 'REVIEW', 'CARD_TOKEN_NOT_RECOGNIZED', 'MEDIUM', 35, 450.00, 'GW-LALU-001'),
(13, '2026-12-10 00:00:00.000000', 2, 'INR', '5812', 'MER-1006', 'APPROVE', 'NO_CONFIGURED_RISK_RULES_TRIGGERED', 'LOW', 0, 450.00, 'GW-LALU-002');

-- --------------------------------------------------------

--
-- Table structure for table `routing_rules`
--

CREATE TABLE `routing_rules` (
  `routing_rule_id` bigint(20) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `mcc` varchar(4) NOT NULL,
  `priority` int(11) NOT NULL,
  `rule_code` varchar(50) NOT NULL,
  `status` varchar(20) NOT NULL,
  `acquirer_id` bigint(20) NOT NULL,
  `network_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `routing_rules`
--

INSERT INTO `routing_rules` (`routing_rule_id`, `currency_code`, `mcc`, `priority`, `rule_code`, `status`, `acquirer_id`, `network_id`) VALUES
(1, 'INR', '5411', 10, 'RULE-MCC5411-INR', 'ACTIVE', 1, 1),
(2, 'INR', '5812', 20, 'RULE-MCC5812-INR', 'ACTIVE', 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `settlement_batches`
--

CREATE TABLE `settlement_batches` (
  `settlement_batch_id` bigint(20) NOT NULL,
  `acquirer_fee_amount` decimal(19,2) NOT NULL,
  `clearing_batch_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `gross_amount` decimal(19,2) NOT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `net_settlement_amount` decimal(19,2) NOT NULL,
  `network_fee_amount` decimal(19,2) NOT NULL,
  `record_count` int(11) NOT NULL,
  `settled_at` datetime(6) DEFAULT NULL,
  `settlement_reference` varchar(100) NOT NULL,
  `settlement_status` varchar(20) NOT NULL,
  `tax_amount` decimal(19,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `settlement_batches`
--

INSERT INTO `settlement_batches` (`settlement_batch_id`, `acquirer_fee_amount`, `clearing_batch_id`, `created_at`, `currency_code`, `gross_amount`, `merchant_code`, `net_settlement_amount`, `network_fee_amount`, `record_count`, `settled_at`, `settlement_reference`, `settlement_status`, `tax_amount`) VALUES
(1, 10.00, 1, '2026-12-06 01:17:29.000000', 'INR', 2000.00, 'MER-1001', 1983.48, 4.00, 1, '2026-12-06 01:17:41.000000', 'STL-POSTMAN-1796500035354', 'SETTLED', 2.52);

-- --------------------------------------------------------

--
-- Table structure for table `settlement_fee_profiles`
--

CREATE TABLE `settlement_fee_profiles` (
  `settlement_fee_profile_id` bigint(20) NOT NULL,
  `acquirer_fee_rate` decimal(7,4) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `merchant_code` varchar(40) NOT NULL,
  `network_fee_rate` decimal(7,4) NOT NULL,
  `status` varchar(20) NOT NULL,
  `tax_rate` decimal(7,4) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `settlement_fee_profiles`
--

INSERT INTO `settlement_fee_profiles` (`settlement_fee_profile_id`, `acquirer_fee_rate`, `created_at`, `merchant_code`, `network_fee_rate`, `status`, `tax_rate`, `updated_at`) VALUES
(1, 0.5000, '2026-12-06 01:02:33.000000', 'MER-1001', 0.2000, 'ACTIVE', 18.0000, '2026-12-06 01:02:33.000000');

-- --------------------------------------------------------

--
-- Table structure for table `settlement_records`
--

CREATE TABLE `settlement_records` (
  `settlement_record_id` bigint(20) NOT NULL,
  `acquirer_fee_amount` decimal(19,2) NOT NULL,
  `clearing_record_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `gross_amount` decimal(19,2) NOT NULL,
  `net_settlement_amount` decimal(19,2) NOT NULL,
  `network_fee_amount` decimal(19,2) NOT NULL,
  `record_status` varchar(20) NOT NULL,
  `settlement_batch_id` bigint(20) NOT NULL,
  `settlement_record_reference` varchar(110) NOT NULL,
  `tax_amount` decimal(19,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `settlement_records`
--

INSERT INTO `settlement_records` (`settlement_record_id`, `acquirer_fee_amount`, `clearing_record_id`, `created_at`, `gross_amount`, `net_settlement_amount`, `network_fee_amount`, `record_status`, `settlement_batch_id`, `settlement_record_reference`, `tax_amount`) VALUES
(1, 10.00, 1, '2026-12-06 01:17:29.000000', 2000.00, 1983.48, 4.00, 'SETTLED', 1, 'STL-1-1', 2.52);

-- --------------------------------------------------------

--
-- Table structure for table `user_notifications`
--

CREATE TABLE `user_notifications` (
  `notification_id` bigint(20) NOT NULL,
  `channel` enum('EMAIL_SIMULATED','IN_APP') NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(80) NOT NULL,
  `event_type` varchar(60) NOT NULL,
  `message` varchar(2000) NOT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `recipient_username` varchar(80) NOT NULL,
  `reference_id` varchar(100) DEFAULT NULL,
  `reference_type` varchar(60) DEFAULT NULL,
  `notification_status` enum('READ','UNREAD') NOT NULL,
  `title` varchar(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_notifications`
--

INSERT INTO `user_notifications` (`notification_id`, `channel`, `created_at`, `created_by`, `event_type`, `message`, `read_at`, `recipient_username`, `reference_id`, `reference_type`, `notification_status`, `title`) VALUES
(1, 'IN_APP', '2026-12-06 13:33:58.000000', 'admin', 'MANUAL_REVIEW_CASE_ASSIGNED', 'A manual review case has been assigned to your operations queue.', NULL, 'operations01', '1', 'REVIEW_CASE', 'UNREAD', 'A review case has been assigned'),
(2, 'IN_APP', '2026-12-06 15:00:35.000000', 'admin', 'PAYMENT_APPROVED', 'Your payment of 150.00 INR at Demo Store was approved. Reference: ALERT-M25-001.', NULL, 'customer01', 'ALERT-M25-001', 'PAYMENT', 'UNREAD', 'Payment approved'),
(3, 'IN_APP', '2026-12-06 15:09:14.000000', 'admin', 'REFUND_COMPLETED', '[SIMULATED EMAIL - no email sent] Hello Customer One, your refund of INR 500 has been processed. Reference: REFUND-1001', NULL, 'customer01', 'REFUND-1001', 'REFUND', 'UNREAD', 'Your refund has been processed');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `accounts`
--
ALTER TABLE `accounts`
  ADD PRIMARY KEY (`account_id`),
  ADD UNIQUE KEY `UK6kplolsdtr3slnvx97xsy2kc8` (`account_number`),
  ADD KEY `FKn6x8pdp50os8bq5rbb792upse` (`customer_id`);

--
-- Indexes for table `account_ledger_entries`
--
ALTER TABLE `account_ledger_entries`
  ADD PRIMARY KEY (`ledger_entry_id`),
  ADD UNIQUE KEY `uk_ledger_entry_reference` (`entry_reference`),
  ADD UNIQUE KEY `uk_ledger_source` (`source_type`,`source_id`),
  ADD KEY `idx_ledger_account_created` (`account_id`,`created_at`);

--
-- Indexes for table `acquirers`
--
ALTER TABLE `acquirers`
  ADD PRIMARY KEY (`acquirer_id`);

--
-- Indexes for table `alert_templates`
--
ALTER TABLE `alert_templates`
  ADD PRIMARY KEY (`template_id`),
  ADD UNIQUE KEY `uk_alert_template_event_channel` (`event_type`,`channel`);

--
-- Indexes for table `app_users`
--
ALTER TABLE `app_users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `uk_app_users_username` (`username`),
  ADD UNIQUE KEY `uk_app_users_email` (`email`);

--
-- Indexes for table `authorization_holds`
--
ALTER TABLE `authorization_holds`
  ADD PRIMARY KEY (`hold_id`),
  ADD UNIQUE KEY `uk_hold_authorization_transaction` (`authorization_transaction_id`),
  ADD KEY `idx_hold_account_status` (`account_id`,`hold_status`);

--
-- Indexes for table `authorization_transactions`
--
ALTER TABLE `authorization_transactions`
  ADD PRIMARY KEY (`authorization_transaction_id`),
  ADD UNIQUE KEY `uk_authorization_transaction_reference` (`transaction_reference`);

--
-- Indexes for table `cards`
--
ALTER TABLE `cards`
  ADD PRIMARY KEY (`card_id`),
  ADD UNIQUE KEY `UKgp02yuws4kxpbq5ujvc28llix` (`card_token`),
  ADD KEY `FK3ta7cnyyuv26sr3j2sxrr10bu` (`customer_id`),
  ADD KEY `FKdjw7dinkpc0f01yk4m57uq2u2` (`account_id`);

--
-- Indexes for table `chargebacks`
--
ALTER TABLE `chargebacks`
  ADD PRIMARY KEY (`chargeback_id`),
  ADD UNIQUE KEY `uk_chargeback_dispute` (`dispute_id`),
  ADD UNIQUE KEY `UKcfbtji0mmc30pawcrw0w3tp7k` (`chargeback_reference`);

--
-- Indexes for table `clearing_batches`
--
ALTER TABLE `clearing_batches`
  ADD PRIMARY KEY (`clearing_batch_id`),
  ADD UNIQUE KEY `uk_clearing_batch_reference` (`batch_reference`),
  ADD KEY `idx_clearing_batch_date_status` (`clearing_date`,`batch_status`);

--
-- Indexes for table `clearing_records`
--
ALTER TABLE `clearing_records`
  ADD PRIMARY KEY (`clearing_record_id`),
  ADD UNIQUE KEY `uk_clearing_capture_ledger` (`capture_ledger_entry_id`),
  ADD UNIQUE KEY `uk_clearing_record_reference` (`clearing_record_reference`),
  ADD KEY `idx_clearing_record_batch` (`clearing_batch_id`),
  ADD KEY `idx_clearing_record_auth` (`authorization_transaction_id`);

--
-- Indexes for table `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`customer_id`);

--
-- Indexes for table `customer_alert_preferences`
--
ALTER TABLE `customer_alert_preferences`
  ADD PRIMARY KEY (`preference_id`),
  ADD UNIQUE KEY `uk_alert_pref_user_event` (`username`,`event_type`);

--
-- Indexes for table `dispute_cases`
--
ALTER TABLE `dispute_cases`
  ADD PRIMARY KEY (`dispute_id`),
  ADD UNIQUE KEY `uk_dispute_reference` (`dispute_reference`),
  ADD UNIQUE KEY `uk_dispute_authorization` (`authorization_transaction_id`);

--
-- Indexes for table `dispute_evidence`
--
ALTER TABLE `dispute_evidence`
  ADD PRIMARY KEY (`evidence_id`),
  ADD KEY `idx_dispute_evidence_case` (`dispute_id`);

--
-- Indexes for table `dispute_status_history`
--
ALTER TABLE `dispute_status_history`
  ADD PRIMARY KEY (`history_id`),
  ADD KEY `idx_dispute_history_case` (`dispute_id`,`changed_at`);

--
-- Indexes for table `manual_review_audit`
--
ALTER TABLE `manual_review_audit`
  ADD PRIMARY KEY (`review_audit_id`);

--
-- Indexes for table `manual_review_cases`
--
ALTER TABLE `manual_review_cases`
  ADD PRIMARY KEY (`review_case_id`),
  ADD UNIQUE KEY `uk_review_risk_assessment` (`risk_assessment_id`),
  ADD KEY `idx_review_status_created` (`case_status`,`created_at`);

--
-- Indexes for table `manual_review_evidence`
--
ALTER TABLE `manual_review_evidence`
  ADD PRIMARY KEY (`review_evidence_id`);

--
-- Indexes for table `manual_review_notes`
--
ALTER TABLE `manual_review_notes`
  ADD PRIMARY KEY (`review_note_id`);

--
-- Indexes for table `merchants`
--
ALTER TABLE `merchants`
  ADD PRIMARY KEY (`merchant_id`);

--
-- Indexes for table `merchant_stores`
--
ALTER TABLE `merchant_stores`
  ADD PRIMARY KEY (`store_id`),
  ADD KEY `FKto2ot3t2pcn8084ikfwreg3wf` (`merchant_id`);

--
-- Indexes for table `merchant_user_mappings`
--
ALTER TABLE `merchant_user_mappings`
  ADD PRIMARY KEY (`mapping_id`),
  ADD UNIQUE KEY `uk_merchant_user_mapping_username` (`username`),
  ADD KEY `idx_merchant_user_mapping_merchant` (`merchant_id`);

--
-- Indexes for table `notification_event_log`
--
ALTER TABLE `notification_event_log`
  ADD PRIMARY KEY (`event_log_id`),
  ADD KEY `idx_notification_event_created` (`event_type`,`created_at`);

--
-- Indexes for table `payment_networks`
--
ALTER TABLE `payment_networks`
  ADD PRIMARY KEY (`network_id`);

--
-- Indexes for table `payment_refunds`
--
ALTER TABLE `payment_refunds`
  ADD PRIMARY KEY (`refund_id`),
  ADD UNIQUE KEY `uk_refund_reference` (`refund_reference`),
  ADD KEY `idx_refund_authorization` (`authorization_transaction_id`);

--
-- Indexes for table `payment_reversals`
--
ALTER TABLE `payment_reversals`
  ADD PRIMARY KEY (`reversal_id`),
  ADD UNIQUE KEY `uk_reversal_authorization` (`authorization_transaction_id`),
  ADD UNIQUE KEY `uk_reversal_reference` (`reversal_reference`);

--
-- Indexes for table `post_capture_reversals`
--
ALTER TABLE `post_capture_reversals`
  ADD PRIMARY KEY (`post_capture_reversal_id`),
  ADD UNIQUE KEY `uk_post_capture_reversal_reference` (`reversal_reference`),
  ADD UNIQUE KEY `uk_post_capture_reversal_authorization` (`authorization_transaction_id`),
  ADD KEY `idx_post_capture_reversal_account` (`account_id`);

--
-- Indexes for table `pos_cash_movements`
--
ALTER TABLE `pos_cash_movements`
  ADD PRIMARY KEY (`cash_movement_id`),
  ADD KEY `idx_pos_cash_movement_shift` (`shift_id`);

--
-- Indexes for table `pos_cash_sales`
--
ALTER TABLE `pos_cash_sales`
  ADD PRIMARY KEY (`cash_sale_id`),
  ADD UNIQUE KEY `uk_pos_cash_sale_reference` (`transaction_reference`);

--
-- Indexes for table `pos_payments`
--
ALTER TABLE `pos_payments`
  ADD PRIMARY KEY (`pos_payment_id`),
  ADD UNIQUE KEY `uk_pos_payment_reference` (`transaction_reference`);

--
-- Indexes for table `pos_shifts`
--
ALTER TABLE `pos_shifts`
  ADD PRIMARY KEY (`shift_id`),
  ADD KEY `idx_pos_shift_user_terminal_status` (`username`,`terminal_code`,`status`);

--
-- Indexes for table `pos_terminals`
--
ALTER TABLE `pos_terminals`
  ADD PRIMARY KEY (`terminal_id`),
  ADD KEY `FK8pt9jggux1ed7tjogxudi0poj` (`store_id`);

--
-- Indexes for table `reconciliation_items`
--
ALTER TABLE `reconciliation_items`
  ADD PRIMARY KEY (`reconciliation_item_id`),
  ADD KEY `idx_recon_item_run` (`reconciliation_run_id`),
  ADD KEY `idx_recon_item_result` (`result_status`);

--
-- Indexes for table `reconciliation_runs`
--
ALTER TABLE `reconciliation_runs`
  ADD PRIMARY KEY (`reconciliation_run_id`),
  ADD UNIQUE KEY `uk_reconciliation_run_reference` (`run_reference`),
  ADD KEY `idx_reconciliation_batch_created` (`settlement_batch_id`,`created_at`);

--
-- Indexes for table `risk_assessments`
--
ALTER TABLE `risk_assessments`
  ADD PRIMARY KEY (`risk_assessment_id`),
  ADD KEY `idx_risk_card_created` (`card_id`,`assessed_at`),
  ADD KEY `idx_risk_reference` (`transaction_reference`);

--
-- Indexes for table `routing_rules`
--
ALTER TABLE `routing_rules`
  ADD PRIMARY KEY (`routing_rule_id`),
  ADD KEY `FKl6wgqghb3r3myxhtpl2sxyd49` (`acquirer_id`),
  ADD KEY `FKh2ohhdfrlveassytjawune50r` (`network_id`);

--
-- Indexes for table `settlement_batches`
--
ALTER TABLE `settlement_batches`
  ADD PRIMARY KEY (`settlement_batch_id`),
  ADD UNIQUE KEY `uk_settlement_reference` (`settlement_reference`),
  ADD UNIQUE KEY `uk_settlement_clearing_merchant` (`clearing_batch_id`,`merchant_code`),
  ADD KEY `idx_settlement_status_created` (`settlement_status`,`created_at`);

--
-- Indexes for table `settlement_fee_profiles`
--
ALTER TABLE `settlement_fee_profiles`
  ADD PRIMARY KEY (`settlement_fee_profile_id`),
  ADD UNIQUE KEY `uk_settlement_fee_merchant` (`merchant_code`);

--
-- Indexes for table `settlement_records`
--
ALTER TABLE `settlement_records`
  ADD PRIMARY KEY (`settlement_record_id`),
  ADD UNIQUE KEY `uk_settlement_clearing_record` (`clearing_record_id`),
  ADD UNIQUE KEY `uk_settlement_record_reference` (`settlement_record_reference`),
  ADD KEY `idx_settlement_record_batch` (`settlement_batch_id`);

--
-- Indexes for table `user_notifications`
--
ALTER TABLE `user_notifications`
  ADD PRIMARY KEY (`notification_id`),
  ADD KEY `idx_notification_recipient_created` (`recipient_username`,`created_at`),
  ADD KEY `idx_notification_recipient_status` (`recipient_username`,`notification_status`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `accounts`
--
ALTER TABLE `accounts`
  MODIFY `account_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `account_ledger_entries`
--
ALTER TABLE `account_ledger_entries`
  MODIFY `ledger_entry_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `acquirers`
--
ALTER TABLE `acquirers`
  MODIFY `acquirer_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `alert_templates`
--
ALTER TABLE `alert_templates`
  MODIFY `template_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `app_users`
--
ALTER TABLE `app_users`
  MODIFY `user_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `authorization_holds`
--
ALTER TABLE `authorization_holds`
  MODIFY `hold_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `authorization_transactions`
--
ALTER TABLE `authorization_transactions`
  MODIFY `authorization_transaction_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `cards`
--
ALTER TABLE `cards`
  MODIFY `card_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `chargebacks`
--
ALTER TABLE `chargebacks`
  MODIFY `chargeback_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `clearing_batches`
--
ALTER TABLE `clearing_batches`
  MODIFY `clearing_batch_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `clearing_records`
--
ALTER TABLE `clearing_records`
  MODIFY `clearing_record_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `customers`
--
ALTER TABLE `customers`
  MODIFY `customer_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `customer_alert_preferences`
--
ALTER TABLE `customer_alert_preferences`
  MODIFY `preference_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `dispute_cases`
--
ALTER TABLE `dispute_cases`
  MODIFY `dispute_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `dispute_evidence`
--
ALTER TABLE `dispute_evidence`
  MODIFY `evidence_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `dispute_status_history`
--
ALTER TABLE `dispute_status_history`
  MODIFY `history_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `manual_review_audit`
--
ALTER TABLE `manual_review_audit`
  MODIFY `review_audit_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `manual_review_cases`
--
ALTER TABLE `manual_review_cases`
  MODIFY `review_case_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `manual_review_evidence`
--
ALTER TABLE `manual_review_evidence`
  MODIFY `review_evidence_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `manual_review_notes`
--
ALTER TABLE `manual_review_notes`
  MODIFY `review_note_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `merchants`
--
ALTER TABLE `merchants`
  MODIFY `merchant_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `merchant_stores`
--
ALTER TABLE `merchant_stores`
  MODIFY `store_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `merchant_user_mappings`
--
ALTER TABLE `merchant_user_mappings`
  MODIFY `mapping_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `notification_event_log`
--
ALTER TABLE `notification_event_log`
  MODIFY `event_log_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `payment_networks`
--
ALTER TABLE `payment_networks`
  MODIFY `network_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `payment_refunds`
--
ALTER TABLE `payment_refunds`
  MODIFY `refund_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `payment_reversals`
--
ALTER TABLE `payment_reversals`
  MODIFY `reversal_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `post_capture_reversals`
--
ALTER TABLE `post_capture_reversals`
  MODIFY `post_capture_reversal_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `pos_cash_movements`
--
ALTER TABLE `pos_cash_movements`
  MODIFY `cash_movement_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `pos_cash_sales`
--
ALTER TABLE `pos_cash_sales`
  MODIFY `cash_sale_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `pos_payments`
--
ALTER TABLE `pos_payments`
  MODIFY `pos_payment_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `pos_shifts`
--
ALTER TABLE `pos_shifts`
  MODIFY `shift_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `pos_terminals`
--
ALTER TABLE `pos_terminals`
  MODIFY `terminal_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `reconciliation_items`
--
ALTER TABLE `reconciliation_items`
  MODIFY `reconciliation_item_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `reconciliation_runs`
--
ALTER TABLE `reconciliation_runs`
  MODIFY `reconciliation_run_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `risk_assessments`
--
ALTER TABLE `risk_assessments`
  MODIFY `risk_assessment_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `routing_rules`
--
ALTER TABLE `routing_rules`
  MODIFY `routing_rule_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `settlement_batches`
--
ALTER TABLE `settlement_batches`
  MODIFY `settlement_batch_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `settlement_fee_profiles`
--
ALTER TABLE `settlement_fee_profiles`
  MODIFY `settlement_fee_profile_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `settlement_records`
--
ALTER TABLE `settlement_records`
  MODIFY `settlement_record_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `user_notifications`
--
ALTER TABLE `user_notifications`
  MODIFY `notification_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `accounts`
--
ALTER TABLE `accounts`
  ADD CONSTRAINT `FKn6x8pdp50os8bq5rbb792upse` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);

--
-- Constraints for table `cards`
--
ALTER TABLE `cards`
  ADD CONSTRAINT `FK3ta7cnyyuv26sr3j2sxrr10bu` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`),
  ADD CONSTRAINT `FKdjw7dinkpc0f01yk4m57uq2u2` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`);

--
-- Constraints for table `merchant_stores`
--
ALTER TABLE `merchant_stores`
  ADD CONSTRAINT `FKto2ot3t2pcn8084ikfwreg3wf` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`merchant_id`);

--
-- Constraints for table `merchant_user_mappings`
--
ALTER TABLE `merchant_user_mappings`
  ADD CONSTRAINT `fk_merchant_user_mapping_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchants` (`merchant_id`);

--
-- Constraints for table `pos_terminals`
--
ALTER TABLE `pos_terminals`
  ADD CONSTRAINT `FK8pt9jggux1ed7tjogxudi0poj` FOREIGN KEY (`store_id`) REFERENCES `merchant_stores` (`store_id`);

--
-- Constraints for table `routing_rules`
--
ALTER TABLE `routing_rules`
  ADD CONSTRAINT `FKh2ohhdfrlveassytjawune50r` FOREIGN KEY (`network_id`) REFERENCES `payment_networks` (`network_id`),
  ADD CONSTRAINT `FKl6wgqghb3r3myxhtpl2sxyd49` FOREIGN KEY (`acquirer_id`) REFERENCES `acquirers` (`acquirer_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
