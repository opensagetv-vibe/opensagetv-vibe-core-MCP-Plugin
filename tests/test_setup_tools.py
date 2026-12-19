"""Bounded setup adapter routes; no network or server mutations."""
import ast
from pathlib import Path
import re
import unittest
from unittest.mock import Mock


class SetupTools(unittest.TestCase):
    def test_hardware_diagnostic_has_exact_identity_and_no_retry(self):
        call=Mock(return_value={'phase':'queued'})
        fn=self.tool('sage_hardware_test',call)
        for params in ({}, {'operation':'shell'}, {'operation':'start','confirm':True,'request_id':'a'*32},
                       {'operation':'start','confirm':1,'request_id':'a'*32,'expected_version':'0.1.36'}):
            with self.assertRaises(ValueError):fn(**params)
        call.assert_not_called()
        fn('start',request_id='a'*32,expected_version='0.1.36',confirm=True,server='wsl')
        self.assertEqual(call.call_args.args,('plugin.hardware_test','wsl'))
        self.assertEqual(call.call_args.kwargs['plugin_id'],'sagetvffmpegpluginlinux')
        call.side_effect=TimeoutError('uncertain')
        with self.assertRaises(TimeoutError):fn('status',job_id='b'*32,platform='windows')
        self.assertEqual(call.call_count,2)

    def tool(self, name, call):
        path = Path(__file__).resolve().parents[1] / 'mcp/src/opensagetv_vibe_core_mcp/server.py'
        node = next(n for n in ast.parse(path.read_text()).body if isinstance(n, ast.FunctionDef) and n.name == name)
        self.assertEqual([ast.unparse(d) for d in node.decorator_list], ['mcp.tool()'])
        node.decorator_list = []
        ns = {'_call': call, 'Any': object, 're': re}
        exec(compile(ast.Module(body=[node], type_ignores=[]), str(path), 'exec'), ns)
        return ns[name]

    def test_read_only_defaults_and_explicit_server(self):
        for tool, action in [('sage_setup_xmltv', 'setup.xmltv'),
                             ('sage_setup_recording_directory', 'setup.recording_directory'),
                             ('sage_setup_capture_input', 'setup.capture_input')]:
            call = Mock(return_value={'checkpoint': 'a' * 64})
            self.tool(tool, call)(server='test-wsl')
            self.assertEqual(call.call_args.args, (action, 'test-wsl'))
            self.assertEqual(call.call_args.kwargs['operation'], 'inspect')
            self.assertIs(call.call_args.kwargs['confirm'], False)

    def test_invalid_writes_do_not_contact_bridge(self):
        call = Mock()
        for tool, operation in [('sage_setup_xmltv', 'apply'),
                                ('sage_setup_recording_directory', 'replace'),
                                ('sage_setup_capture_input', 'configure')]:
            fn = self.tool(tool, call)
            for params in ({'operation': operation}, {'operation': 'shell'}, {'confirm': 1},
                           {'operation': operation, 'confirm': True, 'expected_checkpoint': 'bad'}):
                with self.assertRaises(ValueError): fn(**params)
        call.assert_not_called()

    def test_apply_exact_values_no_mutation_replay(self):
        call = Mock(return_value={'saved': True})
        fn = self.tool('sage_setup_xmltv', call)
        fn('apply', 'a' * 64, 'FTA_60177', 2, '/guide/guide.xml', confirm=True, server='test')
        self.assertEqual(call.call_args.kwargs['provider_id'], 2)
        self.assertEqual(call.call_args.kwargs['source'], '/guide/guide.xml')
        self.assertEqual(call.call_count, 1)
        call.side_effect = RuntimeError('uncertain response')
        with self.assertRaises(RuntimeError): fn('apply', 'a' * 64, 'FTA_60177', 2, '/guide/guide.xml', confirm=True)
        self.assertEqual(call.call_count, 2)

    def test_guide_recording_and_hardware_are_bounded(self):
        call = Mock(return_value={})
        self.tool('sage_guide_current', call)(server='test')
        call.assert_called_once_with('guide.current', 'test', offset=0, limit=25)
        call.reset_mock()
        for params in ({'limit': 51}, {'offset': True}):
            with self.assertRaises(ValueError): self.tool('sage_guide_current', call)(**params)
        for params in ({'operation': 'delete'}, {'operation': 'stop', 'job_id': 'a'*32},
                       {'operation': 'start', 'confirm': True, 'airing_id': True}):
            with self.assertRaises(ValueError): self.tool('sage_test_recording', call)(**params)
        with self.assertRaises(ValueError): self.tool('sage_ffmpeg_hardware_setting', call)('caption_side_channel.bind_address')
        call.assert_not_called()
        self.tool('sage_test_recording', call)('start', airing_id=101, expected_checkpoint='101:123:456', confirm=True, server='test')
        self.assertEqual(call.call_args.args, ('recording.test', 'test'))
        call.reset_mock()
        self.tool('sage_ffmpeg_hardware_setting', call)('hardware.backend', 'nvenc', 'auto', apply=True, confirm=True, server='test')
        self.assertEqual(call.call_args.args, ('plugin.config_set', 'test'))
        self.assertEqual(call.call_args.kwargs['value'], 'nvenc')

    def test_guide_refresh_requires_exact_lineup_checkpoint_and_confirmation(self):
        call = Mock(return_value={'restored': True})
        fn = self.tool('sage_guide_refresh', call)
        fn('inspect', 'FTA_60177', server='lab')
        call.assert_called_once_with('guide.refresh', 'lab', operation='inspect', lineup='FTA_60177',
                                     expected_checkpoint='', request_id='', confirm=False)
        call.reset_mock()
        for params in ({'operation':'request','lineup':'FTA_60177'},
                       {'operation':'shell','lineup':'FTA_60177'},
                       {'operation':'request','lineup':'FTA_60177','confirm':True,'request_id':'a'*32,'expected_checkpoint':'wrong'},
                       {'operation':'request','lineup':'FTA_60177','confirm':True,'request_id':'a'*32,'expected_checkpoint':'OTHER:201:5.1:true'}):
            with self.assertRaises(ValueError): fn(**params)
        call.assert_not_called()
        fn('request','FTA_60177','FTA_60177:201:5.1:true','a'*32,True,'lab')
        self.assertEqual(call.call_args.args,('guide.refresh','lab'))
        self.assertEqual(call.call_args.kwargs['request_id'],'a'*32)

    def test_intel185_profiles_are_fixed_linux_settings(self):
        call=Mock(return_value={});fn=self.tool('sage_ffmpeg_hardware_setting',call)
        for setting in ('stdinctrl.intel185_uhd_open_gop_rate','stdinctrl.intel185_arc_open_gop_rate',
                        'stdinctrl.intel185_completed_eof_loop'):
            with self.assertRaises(ValueError):fn(setting,platform='windows')
            with self.assertRaises(ValueError):fn(setting,'true','false',apply=True)
            call.assert_not_called()
            fn(setting,'true','false',apply=True,confirm=True,server='intel')
            self.assertEqual(call.call_args.args,('plugin.config_set','intel'))
            self.assertEqual(call.call_args.kwargs['setting'],setting)
            call.reset_mock()
        with self.assertRaises(ValueError):fn('stdinctrl.intel185_unknown_rate')
        call.assert_not_called()

    def test_render_node_uses_linux_typed_cas_only(self):
        call=Mock(return_value={});fn=self.tool('sage_ffmpeg_hardware_setting',call)
        for params in ({'platform':'windows'}, {'value':'/dev/sda','expected':'/dev/dri/renderD128','apply':True,'confirm':True},
                       {'value':'/dev/dri/renderD129\n','expected':'/dev/dri/renderD128','apply':True,'confirm':True}):
            with self.assertRaises(ValueError):fn('hardware.linux_render_device',**params)
        call.assert_not_called()
        fn('hardware.linux_render_device','/dev/dri/renderD129','/dev/dri/renderD128',apply=True,confirm=True,server='amd')
        self.assertEqual(call.call_args.args,('plugin.config_set','amd'))
        self.assertEqual(call.call_args.kwargs['value'],'/dev/dri/renderD129')


if __name__ == '__main__': unittest.main()
