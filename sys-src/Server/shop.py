import random
from user import User

class Shop:
    def __init__(self):
        self.amount_lootboxes = 2

    def handle(self, type, user):
        message=""
        if type == "amount":
            message = {'action': 'lootbox', 'data': {'type': 'amount', 'amount': self.amount_lootboxes}}
        elif type == "open" and self.amount_lootboxes != 0:
            self.amount_lootboxes-=1
            item = {"group": 0, "id" : 0}
            item["group"] = random.randint(0,1)

            if(item["group"]==0):
                not_received_skins = [i for i in range(User.NUMBER_OF_CASTLESKINS) if i not in user.castle_skins]
                if not_received_skins:
                    item["id"] = random.choice(not_received_skins)
                    user.castle_skins.append(item["id"])
            elif(item["group"]==1):
                not_received_skins = [i for i in range(User.NUMBER_OF_UNITSKINS) if i not in user.unit_skins]
                if not_received_skins:
                    item["id"] = random.choice(not_received_skins)
                    user.unit_skins.append(item["id"])
            message = {"action": "lootbox", "data": {"type": "open", "group": item["group"], "id": item["id"]}}
            
        
        return message