import unittest
from check_public import classify


class EdgeStatusTests(unittest.TestCase):
    def test_explicit_cloudflare_challenge_is_not_public_success(self):
        self.assertEqual(classify('/', 403, {'cf-mitigated': 'challenge'}, b'challenge'), 'challenge')

    def test_ordinary_denial_or_bad_gateway_still_fails(self):
        for status in (403, 404, 502):
            with self.assertRaises(RuntimeError):
                classify('/', status, {'server': 'cloudflare'}, b'error')

    def test_http_success_with_api_error_still_fails(self):
        with self.assertRaises(RuntimeError):
            classify('/api/projects', 200, {}, b'{"code":500,"data":null}')

    def test_real_public_html_and_api_success(self):
        self.assertEqual(classify('/', 200, {}, b'<!DOCTYPE html><html></html>'), 'passed')
        self.assertEqual(classify('/api/projects', 200, {}, b'{"code":200,"data":{"list":[]}}'), 'passed')


if __name__ == '__main__':
    unittest.main()
