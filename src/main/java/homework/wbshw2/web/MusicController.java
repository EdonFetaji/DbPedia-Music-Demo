package homework.wbshw2.web;

import homework.wbshw2.service.MusicService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/music")
public class MusicController {

    private final MusicService service;
    public MusicController(MusicService service) { this.service = service; }

    @GetMapping
    public String landing() { return "music/index"; }

    @GetMapping("/songs")
    public String songsByYear(@RequestParam(defaultValue = "2025") int year,
                              @RequestParam(defaultValue = "50")  int limit,
                              @RequestParam(defaultValue = "0")   int offset,
                              Model model) {
        model.addAttribute("year", year);
        model.addAttribute("limit", limit);
        model.addAttribute("offset", offset);
        model.addAttribute("rows", service.songsByYear(year, limit, offset));
        return "music/songs";
    }

    @GetMapping("/song")
    public String songDetails(@RequestParam String iri, Model model) {
        model.addAttribute("iri", iri);
        model.addAttribute("rows", service.songDetails(iri));
        return "music/song";
    }

    @GetMapping("/album/tracks")
    public String albumTracks(@RequestParam String iri, Model model) {
        model.addAttribute("iri", iri);
        model.addAttribute("rows", service.albumTracks(iri));
        return "music/album";
    }
}
