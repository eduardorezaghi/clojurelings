(ns clojurelings.macros1
  (:require [clojure.test :refer [deftest is]]))

(defmacro unless [pred body]
  `(if (not ~pred) ~body))

(deftest unless-macro-test
  (is (= :ran (unless false :ran)))
  (is (nil? (unless true :ran)))
  (let [side-effect (atom false)]
    (unless true (reset! side-effect true))
    (is (false? @side-effect))))
