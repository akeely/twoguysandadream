package com.twoguysandadream.resources;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.twoguysandadream.core.LeagueSummary;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@RestController
@RequestMapping(ApiConfiguration.ROOT_PATH + "/owner")
public class OwnerResource {

    private final AuctionUserRepository auctionUserRepository;
    private final TeamRepository teamRepository;

    public OwnerResource(AuctionUserRepository auctionUserRepository, TeamRepository teamRepository) {
        this.auctionUserRepository = auctionUserRepository;
        this.teamRepository = teamRepository;
    }

    @GetMapping("/me")
    public Owner getOwner(@AuthenticationPrincipal Object principal) throws MissingResourceException {

        AuctionUser user = auctionUserRepository.findOrCreate(principal);

        return auctionUserRepository.findOwner(user.id())
                .map(name -> new Owner(name, auctionUserRepository.isAdmin(user.id())))
                .orElseThrow(() -> new MissingResourceException("owner [" + user.id() + "]"));
    }

    @GetMapping("/me/leagues")
    public List<LeagueSummary> getLeagues(@AuthenticationPrincipal Object principal) {

        AuctionUser user = auctionUserRepository.findOrCreate(principal);

        return teamRepository.findLeaguesByOwner(user.id());
    }


    public static final class Owner {

        private final String name;
        private final boolean admin;

        public Owner(String name, boolean admin) {
            this.name = name;
            this.admin = admin;
        }

        public String getName() {
            return name;
        }

        public boolean isAdmin() {
            return admin;
        }
    }
}
