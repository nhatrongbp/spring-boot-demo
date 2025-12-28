package com.example.demo.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.demo.ResponseObject;
import com.example.demo.model.Image;
import com.example.demo.repository.BookRepo;
import com.example.demo.repository.ImageRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
public class ImageController {
    @Autowired
    private ImageRepo imageRepo;
    @Autowired
    private BookRepo bookRepo;
    private CloudinaryService cloudinaryService;// = new CloudinaryService();

    @PostMapping("/image/{bookId}")
    public Image upload(@RequestParam MultipartFile multipartFile, @PathVariable(name="bookId") Long bookId)
            throws IOException, ResponseStatusException {
        if(!bookRepo.existsById(bookId)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Book with id %d not existed", bookId)
            );
        }
//        File file = convert(multipartFile);
//        Map result = cloudinary.uploader().upload(file, ObjectUtils.emptyMap());
//        file.delete();
        Map result = cloudinaryService.upload(multipartFile);
        Image img = new Image();
        img.setUrl(result.get("url").toString());
        img.setPublicId(result.get("public_id").toString());
        img.setBookId(bookId);
        imageRepo.save(img);
        return img;
    }

    @GetMapping("image/{bookId}")
    public Image getImage(@PathVariable("bookId") Long bookId) throws ResponseStatusException{
        Image img = imageRepo.findByBookId(bookId);
        if(img != null){
            return img;
        } else {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Image not found"
            );
        }
    }

    @DeleteMapping("/image/{publicId}")
    public Image delete(@PathVariable("publicId") String publicId) throws IOException {
//        Map result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        Map result = cloudinaryService.delete(publicId);
        Image img = imageRepo.findByPublicId(publicId);
        if(img != null) imageRepo.deleteById(img.getId());
        return img;
    }

//    private File convert(MultipartFile multipartFile) throws IOException {
//        File file = new File(multipartFile.getOriginalFilename());
//        FileOutputStream fo = new FileOutputStream(file);
//        fo.write(multipartFile.getBytes());
//        fo.close();
//        return file;
//    }
}
