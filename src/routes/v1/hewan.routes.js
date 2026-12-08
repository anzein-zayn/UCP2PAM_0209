const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const { authorize } = require('../../middlewares/auth.middleware');
const validate = require('../../middlewares/validate.middleware');
const hewanVal = require('../../validations/hewan.validation');

// Layer authentication: semua endpoint katalog wajib membawa token JWT valid
router.use(authMiddleware);

// Semua pengguna terautentikasi boleh melihat katalog
router.get('/', hewanController.getMany);
router.get('/:id', hewanController.getOne);

// Layer authorization: hanya admin yang boleh mengubah data katalog
router.post('/', authorize('admin'), hewanVal.createHewan, validate, hewanController.create);
router.put('/:id', authorize('admin'), hewanVal.createHewan, validate, hewanController.update);
router.delete('/:id', authorize('admin'), hewanController.remove);

module.exports = router;
