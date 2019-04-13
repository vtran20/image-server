/* Run this script in IMAGE DB */
/*
Alter the IMAGE column to support up to 5 characters as varchar for the image's extension*/

ALTER TABLE dbo.IMAGE ALTER COLUMN EXTENSION varchar (5) ;