package controller;

import model.Profession;
import model.User;
import service.ProfessionResult;
import service.ProfessionService;

import java.util.List;

public class ProfessionController {
    private final ProfessionService professionService;

    public ProfessionController(User currentUser) {
        professionService = new ProfessionService(currentUser);
    }

    public List<Profession> findAll() {
        return professionService.findAll();
    }

    public ProfessionResult create(String professionName) {
        return professionService.create(professionName);
    }

    public ProfessionResult update(Profession profession, String professionName) {
        return professionService.update(profession, professionName);
    }

    public ProfessionResult delete(Profession profession) {
        return professionService.delete(profession);
    }
}
