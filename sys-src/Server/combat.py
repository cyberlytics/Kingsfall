from unit import Unit
from castle import Castle
import math

class Combat:
    def update(self,units,castles):
        killed_units= set()
        destroyed_castles = set()
        for attacker in units:
            if attacker in killed_units:
                continue
            for target in units:
                if attacker.team == target.team or target in killed_units:
                    continue
                if(math.dist((attacker.pos_x,attacker.pos_y), (target.pos_x,target.pos_y))<3):
                    attacker.state = "ATTACKING"
                    target.state = "ATTACKING"
                    attacker.has_attacked=True
                    target.health-=attacker.damage
                    if target.health<=0:
                        killed_units.add(target)
                        target.state = "DEAD"
                    break
            if(not attacker.has_attacked):
                for p in range(len(castles)):
                    castle = castles[p]
                    if castle not in destroyed_castles and castle.team != attacker.team and math.dist((attacker.pos_x,attacker.pos_y), (castle.pos_x,castle.pos_y))<3:
                        attacker.has_attacked=True
                        attacker.state = "ATTACKING"
                        destroyed_castles.add(castle)
            if(not attacker.has_attacked):
                attacker.move(20)
            attacker.has_attacked = False


        return killed_units, destroyed_castles


        

        
