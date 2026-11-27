package com.personalai.assistant.controller;


import com.personalai.assistant.entity.Memory;
import com.personalai.assistant.service.MemoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService){
        this.memoryService  =memoryService;
    }

    @PostMapping
    public Memory saveMemory(@RequestBody Memory memory){
        return memoryService.saveMemory(memory.getContent());
    }

    @GetMapping
    public List<Memory> getAllMemories(){
        return memoryService.getAllMemories();
    }

    @PutMapping("/{id}")
    public Memory updateMemory(
            @PathVariable Long id,
            @RequestBody Memory memory) {

        return memoryService.updateMemory(id, memory.getContent());
    }


    @DeleteMapping("/{id}")
    public String deleteMemory(@PathVariable Long id){
        memoryService.deleteMemory(id);
        return "Memory deleted successfully";
    }
}
