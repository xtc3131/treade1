package org.example.springboot.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class TestMilvusRes {
    public  Long id;
    private String type;
    private String title;
    private String content;
    private List<Float> title_vector;
    private List<Float> content_vector;
    private Float score;
}
