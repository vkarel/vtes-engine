package net.vekn.vtes.cards;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMap;

import net.vekn.vtes.cards.crypt.CryptCardsAaToAl;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;
import net.vekn.vtes.cards.crypt.CryptCardsB;
import net.vekn.vtes.cards.crypt.CryptCardsC;
import net.vekn.vtes.cards.crypt.CryptCardsD;
import net.vekn.vtes.cards.crypt.CryptCardsEtoF;
import net.vekn.vtes.cards.crypt.CryptCardsG;
import net.vekn.vtes.cards.crypt.CryptCardsHtoI;
import net.vekn.vtes.cards.crypt.CryptCardsJ;
import net.vekn.vtes.cards.crypt.CryptCardsK;
import net.vekn.vtes.cards.crypt.CryptCardsL;
import net.vekn.vtes.cards.crypt.CryptCardsMaToMar;
import net.vekn.vtes.cards.crypt.CryptCardsMasToMe;
import net.vekn.vtes.cards.crypt.CryptCardsMfToMz;
import net.vekn.vtes.cards.crypt.CryptCardsNtoO;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;
import net.vekn.vtes.cards.crypt.CryptCardsR;
import net.vekn.vtes.cards.crypt.CryptCardsSaToSe;
import net.vekn.vtes.cards.crypt.CryptCardsShToSz;
import net.vekn.vtes.cards.crypt.CryptCardsT;
import net.vekn.vtes.cards.crypt.CryptCardsUtoV;
import net.vekn.vtes.cards.crypt.CryptCardsWtoZ;


import net.vekn.vtes.cards.library.ally.AllyCardsAtoQ;
import net.vekn.vtes.cards.library.ally.AllyCardsRtoZ;
import net.vekn.vtes.cards.library.equipment.EquipmentCardsAtoR;
import net.vekn.vtes.cards.library.equipment.EquipmentCardsStoZ;
import net.vekn.vtes.cards.library.event.EventCards;
import net.vekn.vtes.cards.library.imbued.ImbuedCards;
import net.vekn.vtes.cards.library.retainer.RetainerCards;
import net.vekn.vtes.cards.library.modifier.ModifierCardsAtoG;
import net.vekn.vtes.cards.library.modifier.ModifierCardsHtoR;
import net.vekn.vtes.cards.library.modifier.ModifierCardsStoZ;
import net.vekn.vtes.cards.library.political.PoliticalCardsAtoP;
import net.vekn.vtes.cards.library.political.PoliticalCardsRtoZ;
import net.vekn.vtes.cards.library.reaction.ReactionCardsAtoK;
import net.vekn.vtes.cards.library.reaction.ReactionCardsLtoZ;
import net.vekn.vtes.cards.library.action.ActionCardsAtoB;
import net.vekn.vtes.cards.library.action.ActionCardsCtoD;
import net.vekn.vtes.cards.library.action.ActionCardsEtoG;
import net.vekn.vtes.cards.library.action.ActionCardsHtoL;
import net.vekn.vtes.cards.library.action.ActionCardsMtoO;
import net.vekn.vtes.cards.library.action.ActionCardsP;
import net.vekn.vtes.cards.library.action.ActionCardsR;
import net.vekn.vtes.cards.library.action.ActionCardsStoT;
import net.vekn.vtes.cards.library.action.ActionCardsUtoZ;
import net.vekn.vtes.cards.library.combat.CombatCardsAtoB;
import net.vekn.vtes.cards.library.combat.CombatCardsCtoE;
import net.vekn.vtes.cards.library.combat.CombatCardsFtoL;
import net.vekn.vtes.cards.library.combat.CombatCardsMtoR;
import net.vekn.vtes.cards.library.combat.CombatCardsS;
import net.vekn.vtes.cards.library.combat.CombatCardsTtoZ;
import net.vekn.vtes.cards.library.master.MasterCardsAtoB;
import net.vekn.vtes.cards.library.master.MasterCardsCtoD;
import net.vekn.vtes.cards.library.master.MasterCardsEtoH;
import net.vekn.vtes.cards.library.master.MasterCardsItoO;
import net.vekn.vtes.cards.library.master.MasterCardsPtoR;
import net.vekn.vtes.cards.library.master.MasterCardsStoU;
import net.vekn.vtes.cards.library.master.MasterCardsVtoZ;
/**
 * Factory and registry initializing the standard VTES card database.
 */
public final class StandardCards {
    private static final List<Consumer<Map<String, Card>>> REGISTRARS = List.of(
            // Crypt (Vampires & Imbued) — alphabetical (ignoring leading "The ")
            CryptCardsAaToAl::registerPart1,
            CryptCardsAaToAl::registerPart2,
            CryptCardsAaToAl::registerPart3,
            CryptCardsAmToAz::registerPart1,
            CryptCardsAmToAz::registerPart2,
            CryptCardsAmToAz::registerPart3,
            CryptCardsAmToAz::registerPart4,
            CryptCardsB::registerPart1,
            CryptCardsB::registerPart2,
            CryptCardsB::registerPart3,
            CryptCardsC::registerPart1,
            CryptCardsC::registerPart2,
            CryptCardsC::registerPart3,
            CryptCardsD::registerPart1,
            CryptCardsD::registerPart2,
            CryptCardsD::registerPart3,
            CryptCardsEtoF::registerPart1,
            CryptCardsEtoF::registerPart2,
            CryptCardsEtoF::registerPart3,
            CryptCardsEtoF::registerPart4,
            CryptCardsG::registerPart1,
            CryptCardsG::registerPart2,
            CryptCardsG::registerPart3,
            CryptCardsHtoI::registerPart1,
            CryptCardsHtoI::registerPart2,
            CryptCardsHtoI::registerPart3,
            CryptCardsHtoI::registerPart4,
            CryptCardsJ::registerPart1,
            CryptCardsJ::registerPart2,
            CryptCardsJ::registerPart3,
            CryptCardsK::registerPart1,
            CryptCardsK::registerPart2,
            CryptCardsK::registerPart3,
            CryptCardsL::registerPart1,
            CryptCardsL::registerPart2,
            CryptCardsL::registerPart3,
            CryptCardsL::registerPart4,
            CryptCardsMaToMar::registerPart1,
            CryptCardsMaToMar::registerPart2,
            CryptCardsMasToMe::registerPart1,
            CryptCardsMasToMe::registerPart2,
            CryptCardsMfToMz::registerPart1,
            CryptCardsMfToMz::registerPart2,
            CryptCardsNtoO::registerPart1,
            CryptCardsNtoO::registerPart2,
            CryptCardsNtoO::registerPart3,
            CryptCardsPtoQ::registerPart1,
            CryptCardsPtoQ::registerPart2,
            CryptCardsR::registerPart1,
            CryptCardsR::registerPart2,
            CryptCardsR::registerPart3,
            CryptCardsSaToSe::registerPart1,
            CryptCardsSaToSe::registerPart2,
            CryptCardsShToSz::registerPart1,
            CryptCardsShToSz::registerPart2,
            CryptCardsT::registerPart1,
            CryptCardsT::registerPart2,
            CryptCardsT::registerPart3,
            CryptCardsUtoV::registerPart1,
            CryptCardsUtoV::registerPart2,
            CryptCardsUtoV::registerPart3,
            CryptCardsWtoZ::registerPart1,
            CryptCardsWtoZ::registerPart2,
            // Library — alphabetical (ignoring leading "The ")
            // Library — Event
            EventCards::registerPart1,
            EventCards::registerPart2,
            // Library — Imbued
            ImbuedCards::registerPart1,
            // Library — Retainer
            RetainerCards::registerPart1,
            RetainerCards::registerPart2,
            // Library — Ally
            AllyCardsAtoQ::registerPart1,
            AllyCardsAtoQ::registerPart2,
            AllyCardsAtoQ::registerPart3,
            AllyCardsRtoZ::registerPart1,
            AllyCardsRtoZ::registerPart2,
            // Library — Equipment
            EquipmentCardsAtoR::registerPart1,
            EquipmentCardsAtoR::registerPart2,
            EquipmentCardsAtoR::registerPart3,
            EquipmentCardsAtoR::registerPart4,
            EquipmentCardsStoZ::registerPart1,
            EquipmentCardsStoZ::registerPart2,
            // Library — Political
            PoliticalCardsAtoP::registerPart1,
            PoliticalCardsAtoP::registerPart2,
            PoliticalCardsAtoP::registerPart3,
            PoliticalCardsAtoP::registerPart4,
            PoliticalCardsAtoP::registerPart5,
            PoliticalCardsRtoZ::registerPart1,
            PoliticalCardsRtoZ::registerPart2,
            // Library — Reaction
            ReactionCardsAtoK::registerPart1,
            ReactionCardsAtoK::registerPart2,
            ReactionCardsAtoK::registerPart3,
            ReactionCardsLtoZ::registerPart1,
            ReactionCardsLtoZ::registerPart2,
            ReactionCardsLtoZ::registerPart3,
            // Library — Modifier
            ModifierCardsAtoG::registerPart1,
            ModifierCardsAtoG::registerPart2,
            ModifierCardsAtoG::registerPart3,
            ModifierCardsHtoR::registerPart1,
            ModifierCardsHtoR::registerPart2,
            ModifierCardsHtoR::registerPart3,
            ModifierCardsStoZ::registerPart1,
            ModifierCardsStoZ::registerPart2,
            ModifierCardsStoZ::registerPart3,
            // Library — Action
            ActionCardsAtoB::registerPart1,
            ActionCardsAtoB::registerPart2,
            ActionCardsCtoD::registerPart1,
            ActionCardsCtoD::registerPart2,
            ActionCardsCtoD::registerPart3,
            ActionCardsEtoG::registerPart1,
            ActionCardsEtoG::registerPart2,
            ActionCardsHtoL::registerPart1,
            ActionCardsHtoL::registerPart2,
            ActionCardsMtoO::registerPart1,
            ActionCardsMtoO::registerPart2,
            ActionCardsP::registerPart1,
            ActionCardsP::registerPart2,
            ActionCardsR::registerPart1,
            ActionCardsR::registerPart2,
            ActionCardsStoT::registerPart1,
            ActionCardsStoT::registerPart2,
            ActionCardsStoT::registerPart3,
            ActionCardsUtoZ::registerPart1,
            // Library — Combat
            CombatCardsAtoB::registerPart1,
            CombatCardsAtoB::registerPart2,
            CombatCardsCtoE::registerPart1,
            CombatCardsCtoE::registerPart2,
            CombatCardsCtoE::registerPart3,
            CombatCardsFtoL::registerPart1,
            CombatCardsFtoL::registerPart2,
            CombatCardsFtoL::registerPart3,
            CombatCardsMtoR::registerPart1,
            CombatCardsMtoR::registerPart2,
            CombatCardsS::registerPart1,
            CombatCardsS::registerPart2,
            CombatCardsTtoZ::registerPart1,
            CombatCardsTtoZ::registerPart2,
            // Library — Master
            MasterCardsAtoB::registerPart1,
            MasterCardsAtoB::registerPart2,
            MasterCardsCtoD::registerPart1,
            MasterCardsCtoD::registerPart2,
            MasterCardsCtoD::registerPart3,
            MasterCardsEtoH::registerPart1,
            MasterCardsEtoH::registerPart2,
            MasterCardsEtoH::registerPart3,
            MasterCardsItoO::registerPart1,
            MasterCardsItoO::registerPart2,
            MasterCardsItoO::registerPart3,
            MasterCardsPtoR::registerPart1,
            MasterCardsPtoR::registerPart2,
            MasterCardsPtoR::registerPart3,
            MasterCardsStoU::registerPart1,
            MasterCardsStoU::registerPart2,
            MasterCardsStoU::registerPart3,
            MasterCardsVtoZ::registerPart1,
            MasterCardsVtoZ::registerPart2);

    private StandardCards() {
    }

    /**
     * Initializes and returns a {@link Cards} repository containing all standard VTES cards.
     *
     * @return the populated standard cards repository
     */
    public static Cards create() {
        Map<String, Card> cards = new HashMap<>();
        runRegistrars(cards, REGISTRARS);
        return new CardsRepository(ImmutableMap.copyOf(cards));
    }

    /**
     * Executes each card registrar in order through a shared megamorphic dispatch loop so
     * GraalVM native-image single-callsite inlining does not collapse all card registrations
     * into a single oversized compiler graph, rejecting duplicate card IDs.
     *
     * @param cards      destination map keyed by card id
     * @param registrars ordered list of shard registrars to invoke
     */
    static void runRegistrars(Map<String, Card> cards, List<Consumer<Map<String, Card>>> registrars) {
        Map<String, Card> uniqueCards = new AbstractMap<>() {
            @Override
            public Card put(String key, Card value) {
                Card previous = cards.putIfAbsent(key, value);
                if (previous != null) {
                    throw new IllegalStateException("Duplicate standard card ID registered: " + key);
                }
                return null;
            }

            @Override
            public Set<Entry<String, Card>> entrySet() {
                return cards.entrySet();
            }
        };
        for (Consumer<Map<String, Card>> registrar : registrars) {
            registrar.accept(uniqueCards);
        }
    }
}
