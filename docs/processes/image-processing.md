# Image Processing

## Image DB
- species_image
  - species_id:int (FK)
  - image_id:int (FK)
- image
  - image_id:int (PK)
  - source_url:string (to track from where this image was first pulled)
  - local_path:string (if we go with on-disc storage which should be most performant)
  - size_bytes:long
  - mime_type:string
  - insert_date:datetime

### Population
- part of ETL pipeline (since only source data knows if it has images)
- 

## Image service
- PHP that, given `image_id` as QS param, reads and serves up that image data in response
- configured with root directory for image data (for relative `image.local_path` paths)
