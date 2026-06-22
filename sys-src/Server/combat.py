from unit import Unit
from castle import Castle
import math
import random

"""
This class is responsible for combat
"""
class Combat:
    def update(self,units,castles,tick_duration):
        killed_units= set()
        destroyed_castles = set()
        random.shuffle(units)
        for attacker in units:
            for target in units:
                if attacker.team == target.team or target in killed_units:
                    continue
                distance_to_target = math.dist((attacker.pos_x,attacker.pos_y), (attacker.target_x, attacker.target_y))
                if(distance_to_target <= 0.01 and math.dist((attacker.pos_x,attacker.pos_y), (target.pos_x,target.pos_y))<50):
                    attacker.state = "ATTACKING"
                    target.state = "ATTACKING"
                    attacker.has_attacked=True
                    target.health-=attacker.damage
                    if target.health<=0:
                        print("unit_dead")
                        killed_units.add(target)
                        target.state = "DEAD"
                    break
            if(not attacker.has_attacked): 
                for p in range(len(castles)):
                    castle = castles[p] 
                    if castle not in destroyed_castles and castle.team != attacker.team and math.dist((attacker.pos_x,attacker.pos_y), (castle.pos_x,castle.pos_y))<100:
                        attacker.has_attacked=True
                        attacker.state = "ATTACKING"
                        castle.health-=attacker.damage
                        if castle.health<=0:
                            print("castle_dead")
                            destroyed_castles.add(castle)
                        
            if(not attacker.has_attacked):
                attacker.move(tick_duration)
            attacker.has_attacked = False


        return killed_units, destroyed_castles


        

        
