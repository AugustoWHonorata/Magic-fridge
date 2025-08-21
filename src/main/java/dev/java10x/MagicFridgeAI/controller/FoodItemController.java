package dev.java10x.MagicFridgeAI.controller;

import dev.java10x.MagicFridgeAI.model.FoodItem;
import dev.java10x.MagicFridgeAI.service.FoodItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/food")
public class FoodItemController {
    private FoodItemService service;

    public FoodItemController(FoodItemService service) {
        this.service = service;
    }
    //POST
    @PostMapping
    public ResponseEntity<FoodItem> criar(@RequestBody FoodItem foodItem){
        FoodItem salvo = service.criar(foodItem);
        return ResponseEntity.ok(salvo);
    }

    //GET
    @GetMapping
    public ResponseEntity<List<FoodItem>> listar(){
        List<FoodItem> lista = service.listar();
        return ResponseEntity.ok(lista);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Optional<FoodItem>> listerPorId(@PathVariable Long id){
        Optional<FoodItem> item = service.listarPorId(id);
        return ResponseEntity.ok(item);
    }

    //UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<FoodItem> atualizar(@RequestBody FoodItem foodItem, @PathVariable Long id) {
        return service.buscarPorId(id).
                map(itemExistente -> {
                    foodItem.setId(itemExistente.getId());
                    FoodItem atualizado = service.atualizar(foodItem);
                    return ResponseEntity.ok(atualizado);
                }).orElse(ResponseEntity.notFound().build());
    }

    //DELETE
    @DeleteMapping("/{id}")
    public  ResponseEntity<Void> excluir(@PathVariable Long id){
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
