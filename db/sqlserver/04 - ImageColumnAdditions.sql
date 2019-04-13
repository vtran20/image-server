/*
   Friday, February 18, 20112:17:48 PM
   User: imageuser
   Server: MOXIE-PS\SQLEXPRESS
   Database: images
   Application:
*/

/* To prevent any potential data loss issues, you should review this script in detail before running it outside the context of the database designer.*/

BEGIN TRANSACTION
SET QUOTED_IDENTIFIER ON
SET ARITHABORT ON
SET NUMERIC_ROUNDABORT OFF
SET CONCAT_NULL_YIELDS_NULL ON
SET ANSI_NULLS ON
SET ANSI_PADDING ON
SET ANSI_WARNINGS ON
COMMIT

BEGIN TRANSACTION
GO
ALTER TABLE dbo.IMAGE ADD
                IMAGES_PATH_OVERRIDE varchar(255) NULL,
                SUB_DIRECTORY varchar(255) NULL
GO

ALTER TABLE dbo.IMAGE SET (LOCK_ESCALATION = TABLE)
GO

COMMIT