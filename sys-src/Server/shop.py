import random
from user import User
"""
This class is responsible for the client buying lootboxes
"""
class Shop:
    def __init__(self):
        self.amount_lootboxes = 2

    def handle(self, type, user):
        self.amount_lootboxes = user.dbhandler.get_lootboxes(user.name)

        message=""
        if type == "amount":
            message = {'action': 'lootbox', 'data': {'type': 'amount', 'amount': self.amount_lootboxes}}
        elif type == "open" and self.amount_lootboxes != 0:
            self.amount_lootboxes-=1
            user.dbhandler.open_lootbox(user.name)

            item = {"group": 0, "id" : 0}
            item["group"] = random.randint(0,1)

            if item["group"]==0:
                skin_type = "castle"
                max_skins = User.NUMBER_OF_CASTLESKINS
                owned_skins = user.castle_skins
            else:
                skin_type = "unit"
                max_skins = User.NUMBER_OF_UNITSKINS
                owned_skins = user.unit_skins

            not_received_skins = [i for i in range(max_skins) if i not in owned_skins]
            if not_received_skins:
                item["id"] = random.choice(not_received_skins)
                user.update_skins(skin_type, item["id"])
                user.dbhandler.update_statistics_lootbox(user.name, True)
            else:
                user.dbhandler.update_statistics_lootbox(user.name, False)
                
            message = {"action": "lootbox", "data": {"type": "open", "group": item["group"], "id": item["id"]}}
            
        
        return message