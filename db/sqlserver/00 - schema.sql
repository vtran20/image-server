IF EXISTS (SELECT * FROM sysobjects WHERE id = OBJECT_ID(N'[FOLDER]') AND OBJECTPROPERTY(id, N'ISUSERTABLE') = 1)
drop table FOLDER ;

create table FOLDER (
	[FOLDER_ID] int PRIMARY KEY IDENTITY (1, 1) NOT NULL,
	[PARENT_FOLDER_ID] int NULL,
	[NAME] [varchar](255) NOT NULL,
	[UPDATED_DATE] [datetime] NOT NULL,
	[CREATED_DATE] [datetime] NOT NULL
) ;

IF EXISTS (SELECT * FROM sysobjects WHERE id = OBJECT_ID(N'[IMAGE]') AND OBJECTPROPERTY(id, N'ISUSERTABLE') = 1)
drop table IMAGE ;

create table IMAGE (
	[NAME] [varchar](255) NOT NULL,
	[EXTENSION] [char](3) NULL,
	[FOLDER_ID] int NULL,
	[UPDATED_DATE] [datetime] NOT NULL,
	[CREATED_DATE] [datetime] NOT NULL,
	[WIDTH] [int] NULL,
	[HEIGHT] [int] NULL,
	[ZOOM_LEVELS] [int] NULL,
	[ZOOM_WIDTHS] [varchar](255) NULL,
	[ZOOM_HEIGHTS] [varchar](255) NULL,
	[ORIGINAL_FILENAME] [varchar](255) NOT NULL,
	[PROCESSED_FLAG] [char](1) NULL,
) ;

ALTER table IMAGE add [SIZE] [int] NOT NULL default 0;