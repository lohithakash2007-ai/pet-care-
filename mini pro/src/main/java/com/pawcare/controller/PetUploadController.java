package com.pawcare.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pets")
public class PetUploadController {
    @PostMapping(value="/upload-photo",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String,Object> upload(@RequestParam("file")MultipartFile file){
        if(file.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File is required");
        if(file.getSize()>5*1024*1024)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Image exceeds 5 MB");
        String type=file.getContentType();
        if(type==null||!(type.equals("image/jpeg")||type.equals("image/png")||type.equals("image/webp")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only JPEG, PNG, or WebP images are allowed");
        try{
            Path dir=Paths.get("uploads");Files.createDirectories(dir);
            String ext=type.equals("image/png")?".png":type.equals("image/webp")?".webp":".jpg";
            Path target=dir.resolve(UUID.randomUUID()+ext);
            Files.copy(file.getInputStream(),target,StandardCopyOption.REPLACE_EXISTING);
            return Map.of("photo_url","/uploads/"+target.getFileName());
        }catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not store image");}
    }
}
