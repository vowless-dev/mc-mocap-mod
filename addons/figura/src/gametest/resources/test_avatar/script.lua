vanilla_model.PLAYER:setVisible(false)
local hat = models.model.Head.Hat
hat:setVisible(false)

local pingCount = 0
avatar:store("hat", false)
avatar:store("text", "")
avatar:store("pings", pingCount)

local function countPing()
	pingCount = pingCount + 1
	avatar:store("pings", pingCount)
end

function pings.hat(visible)
	hat:setVisible(visible)
	avatar:store("hat", visible)
	countPing()
end

function pings.wave(text)
	animations.model.wave:play()
	avatar:store("text", text)
	countPing()
end
